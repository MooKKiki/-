package com.hmlab.ensp.gateway;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hmlab.ensp.gateway.GatewayTypes.*;
import com.hmlab.ensp.simulation.CommandOrderValidator;
import com.hmlab.ensp.simulation.DeviceStateEngine;
import com.hmlab.ensp.simulation.SimulationException;
import com.hmlab.ensp.simulation.SimulationRetriever;
import com.hmlab.ensp.simulation.SimulationRetriever.Evidence;
import com.hmlab.ensp.simulation.VrpCompletion;
import com.hmlab.ensp.workbench.KnowledgeCatalog;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * gateway 核心服务：把机房场景与终端命令翻译成多轮对话交给大模型，解析回显/提示符/判定。
 * 绑定关卡时，命令的 A→B→C 先后关系先由确定性命令注册表拦截（ORDER_ERROR 不调模型、
 * 不推进 revision）；其余合法性/回显仍由模型判定，模型只负责解释与拟真输出。
 */
@Service
public class GatewayService {
    /** 命令端到端耗时埋点：与 SimulationRetriever 的 [RAG开始]/[RAG结束] 同一 logger，文件里可直接串读。 */
    private static final Logger perf = LoggerFactory.getLogger("com.hmlab.ensp.perf");
    /** VRP 命令补全纯函数：只依赖设备类型/提示符/接口清单，不读写会话。 */
    private static final VrpCompletion COMPLETION = new VrpCompletion();
    /** 第四关三层命令的确定性状态引擎：只维护规范视图与三层配置，不依赖模型。 */
    private static final DeviceStateEngine STATE_ENGINE = new DeviceStateEngine();
    private final SessionStore store;
    private final GatewayModel model;
    private final SimulationRetriever retriever;
    private final ObjectMapper mapper;
    private final CommandOrderValidator orderValidator;
    private final boolean orderValidation;
    private final SessionContextLogger contextLogger;
    private final KnowledgeCatalog catalog;
    private final ContextCompressor compressor;
    /** 模型上下文窗口（token），用于日志估算占比与压缩触发阈值。 */
    private final int contextWindowTokens;
    /** levelId → (stepId → step)：把已确立的步骤 ID 渲染成模型能读懂的教材命令文本。 */
    private final Map<String, Map<String, KnowledgeCatalog.Step>> stepsByLevel = new ConcurrentHashMap<>();

    public GatewayService(SessionStore store, GatewayModel model, SimulationRetriever retriever, KnowledgeCatalog catalog,
                          ObjectMapper mapper, CommandOrderValidator orderValidator,
                          @Value("${gateway.order-validation:true}") boolean orderValidation,
                          SessionContextLogger contextLogger,
                          @Value("${gateway.context-usage.window-tokens:1048576}") int contextWindowTokens,
                          ContextCompressor compressor) {
        this.store = store; this.model = model; this.retriever = retriever; this.mapper = mapper;
        this.catalog = catalog;
        this.orderValidator = orderValidator;
        this.orderValidation = orderValidation;
        this.contextLogger = contextLogger;
        this.contextWindowTokens = contextWindowTokens;
        this.compressor = compressor;
    }

    /** 初始化会话：登记场景，并向模型发送场景交代消息，返回其复述摘要作为确认。 */
    public SessionAck createSession(SceneRequest raw) {
        SceneRequest request = normalize(raw);
        validateScene(request);
        if (!model.configured()) throw new SimulationException("AI_NOT_CONFIGURED", "请先配置模型服务后再初始化场景。", 503);
        String canonical = canonicalScene(request);
        var session = store.create(request, canonical);
        String sceneTurn = GatewayPrompt.SCENE_ACKInstruction + canonical;
        long t0 = System.nanoTime();
        contextLogger.logMessage(new ChatMessage("system", GatewayPrompt.SYSTEM));   // 文件首行
        ChatMessage sceneUser = new ChatMessage("user", sceneTurn);
        contextLogger.logMessage(sceneUser);                                         // 请求前先落盘
        String ack = model.reply(GatewayPrompt.SYSTEM, List.of(sceneUser));
        long tModel = System.nanoTime();
        ack = clean(ack);
        contextLogger.logMessage(new ChatMessage("assistant", ack));
        // 快照式：场景不再作为长期锚点入 history，拓扑由每轮 snapshotTurn 承载。
        perf.info("[命令耗时] 场景初始化 level=\"{}\" 设备={}台 模型={}ms 总={}ms",
            request.levelId() == null ? "" : request.levelId(), request.devices().size(), ms(tModel - t0), ms(tModel - t0));
        return new SessionAck(session.id.toString(), ack);
    }

    /** 提交一条终端命令：先过确定性顺序门禁，再拼 RAG 证据发模型，解析回显/提示符/判定并写回会话。 */
    public CommandResponse submit(UUID sessionId, CommandRequest request) {
        long t0 = System.nanoTime();
        if (request == null || request.deviceId() == null || request.deviceId().isBlank()
            || request.command() == null || request.command().isBlank() || request.command().length() > 2000
            || request.command().chars().anyMatch(c -> c < 32 || c == 127 || c == 0x2028 || c == 0x2029))
            throw new SimulationException("INVALID_COMMAND", "请提供有效的设备与单行命令。", 400);
        var session = session(sessionId);
        if (!session.lock.tryLock()) throw new SimulationException("BUSY", "当前会话仍在处理上一条命令。", 409);
        try {
            // 自由描述模式（场景无设备清单）时不做 deviceId 校验，命令里的设备名原样交给模型。
            if (!session.scene.devices().isEmpty() && device(session.scene, request.deviceId()).isEmpty())
                throw new SimulationException("UNKNOWN_DEVICE", "该设备不在当前场景中。", 400);
            // 确定性跳步拦截：仅当命令精确命中注册表且前置未完成时生效，不走模型、状态不变。
            CommandOrderValidator.Result gate = orderGate(session, request);
            if (orderValidation && "ORDER_ERROR".equals(gate.code())) {
                var prompt = fallbackPrompt(session, request.deviceId());
                String reason = gate.message() + "缺少前置：" + String.join("、", gate.prerequisiteIds())
                    + "；当前可先执行：" + String.join("、", gate.nextAllowedActions()) + "。";
                perf.info("[命令耗时] device={} cmd=\"{}\" 确定性门禁拦截（未调模型） 总={}ms",
                    request.deviceId(), clip(request.command()), ms(System.nanoTime() - t0));
                return new CommandResponse("% 命令被拒绝（教材步骤顺序校验）。\n" + reason, prompt,
                    new Judgement("ORDER_ERROR", reason), List.of(), null);
            }
            logRagHost(session.scene, request.deviceId());
            List<Evidence> evidence = retriever.retrieve(
                session.scene.levelId() == null ? "" : session.scene.levelId(), request.deviceId(),
                inferredView(session, request.deviceId()), request.command());
            long tRag = System.nanoTime();
            String userTurn = commandTurn(request, evidence);
            // 快照式上下文：拓扑/状态快照 + 摘要 + 最近历史 + 本轮命令；超窗口预算时先压缩再重建。
            String snapshot = snapshotTurn(session);
            ContextCompressor.Assembly assembly = compressor.prepare(session, snapshot, userTurn);
            List<ChatMessage> messages = assembly.messages();
            logCompressionMarker(assembly);
            ContextUsage usage = contextUsage(messages);
            logContextUsage(request.deviceId(), request.command(), usage);
            // 上下文日志按消息逐条追加：用户行自带当前快照，紧接着等待并追加助手回复行。
            contextLogger.logMessage(new ChatMessage("user", snapshot + "\n\n" + userTurn));

            String reply;
            try {
                reply = clean(model.reply(GatewayPrompt.SYSTEM, messages));
            } catch (SimulationException ex) {
                if (!"CONTEXT_OVERFLOW".equals(ex.code())) throw ex;
                // 上游判定超限：按更激进档位强制压缩后重试一次。
                assembly = compressor.force(session, snapshot, userTurn);
                messages = assembly.messages();
                logCompressionMarker(assembly);
                usage = contextUsage(messages);
                logContextUsage(request.deviceId(), request.command(), usage);
                reply = clean(model.reply(GatewayPrompt.SYSTEM, messages));
            }
            long tModel = System.nanoTime();
            contextLogger.logMessage(new ChatMessage("assistant", reply));
            Parsed parsed = parse(reply, session, request.deviceId());
            CommandStateResult ruling = resolveCommand(session, request, gate, parsed);
            Judgement judgement = ruling.judgement();

            synchronized (session.history) {
                session.history.add(new ChatMessage("user", userTurn));
                session.history.add(new ChatMessage("assistant", reply));
            }
            // 模型执行成功（非 ERROR）且命令在注册表内就绪：原子提交已完成动作与 revision。
            if (gate.accepted() && gate.stateChanged() && !"ERROR".equals(judgement.verdict()))
                session.putOrderState(request.deviceId(),
                    new SessionStore.OrderState(gate.completedActions(), gate.revision()));
            store.save(session);   // 本轮历史/提示符/顺序状态变更后落一份快照，重启可恢复
            perf.info("[命令耗时] device={} cmd=\"{}\" 证据={} RAG={}ms 模型={}ms 上下文={}条≈{}tok({}%) 输出≈{}tok 输入+输出≈{}tok({}%) 总={}ms verdict={}",
                request.deviceId(), clip(request.command()), evidence.size(), ms(tRag - t0), ms(tModel - tRag),
                messages.size(), usage.totalTokens(), percent(usage.totalTokens()),
                TokenEstimator.estimate(reply), usage.totalTokens() + TokenEstimator.estimate(reply),
                percent(usage.totalTokens() + TokenEstimator.estimate(reply)),
                ms(System.nanoTime() - t0), judgement.verdict());
            // 把本次注入给模型的 chunk 明细随响应返回，前端/机房可直接查看召回内容与 RRF 分。
            List<RagChunk> chunks = evidence.stream()
                .map(e -> new RagChunk(e.id(), e.score(), e.type(), e.reviewStatus(), e.source(), e.content()))
                .toList();
            return new CommandResponse(parsed.output(), ruling.prompt(), judgement, chunks, ruling.state());
        } finally { session.lock.unlock(); }
    }

    /** 流式回调聚合点：仅由 gateway.html 调试前端的 SSE 端使用；机房生产仍走非流式 submit。 */
    public interface StreamSink {
        /** RAG 证据与耗时（模型开始前即推，前端可边等边看召回）。 */
        void evidence(List<RagChunk> chunks, long ragMs);
        /** 模型原始增量（含尾部提示符行与 [JUDGEMENT] 行，由前端渲染时剥离）。 */
        void token(String delta);
        /** 结束：返回与非流式 submit 一致的干净响应 + 调试附加（耗时/上下文条数/原始输出）。 */
        void done(CommandResponse response, long modelMs, int contextCount, String raw);
    }

    /** 流式提交：与 submit 同一条链路（门禁/RAG/快照/窗口/写回），但把模型输出逐段推给 sink。 */
    public CommandResponse submitStream(UUID sessionId, CommandRequest request, StreamSink sink) {
        long t0 = System.nanoTime();
        if (request == null || request.deviceId() == null || request.deviceId().isBlank()
            || request.command() == null || request.command().isBlank() || request.command().length() > 2000
            || request.command().chars().anyMatch(c -> c < 32 || c == 127 || c == 0x2028 || c == 0x2029))
            throw new SimulationException("INVALID_COMMAND", "请提供有效的设备与单行命令。", 400);
        var session = session(sessionId);
        if (!session.lock.tryLock()) throw new SimulationException("BUSY", "当前会话仍在处理上一条命令。", 409);
        try {
            if (!session.scene.devices().isEmpty() && device(session.scene, request.deviceId()).isEmpty())
                throw new SimulationException("UNKNOWN_DEVICE", "该设备不在当前场景中。", 400);
            CommandOrderValidator.Result gate = orderGate(session, request);
            if (orderValidation && "ORDER_ERROR".equals(gate.code())) {
                var prompt = fallbackPrompt(session, request.deviceId());
                String reason = gate.message() + "缺少前置：" + String.join("、", gate.prerequisiteIds())
                    + "；当前可先执行：" + String.join("、", gate.nextAllowedActions()) + "。";
                String out = "% 命令被拒绝（教材步骤顺序校验）。\n" + reason;
                var resp = new CommandResponse(out, prompt, new Judgement("ORDER_ERROR", reason), List.of(), null);
                sink.evidence(List.of(), 0);
                sink.token(out);
                sink.done(resp, 0, 0, out);
                perf.info("[命令耗时] device={} cmd=\"{}\" 确定性门禁拦截（未调模型） 总={}ms",
                    request.deviceId(), clip(request.command()), ms(System.nanoTime() - t0));
                return resp;
            }
            logRagHost(session.scene, request.deviceId());
            List<Evidence> evidence = retriever.retrieve(
                session.scene.levelId() == null ? "" : session.scene.levelId(), request.deviceId(),
                inferredView(session, request.deviceId()), request.command());
            long tRag = System.nanoTime();
            List<RagChunk> chunks = evidence.stream()
                .map(e -> new RagChunk(e.id(), e.score(), e.type(), e.reviewStatus(), e.source(), e.content()))
                .toList();
            String userTurn = commandTurn(request, evidence);
            String snapshot = snapshotTurn(session);
            ContextCompressor.Assembly assembly = compressor.prepare(session, snapshot, userTurn);
            List<ChatMessage> messages = assembly.messages();
            logCompressionMarker(assembly);
            ContextUsage usage = contextUsage(messages);
            logContextUsage(request.deviceId(), request.command(), usage);
            contextLogger.logMessage(new ChatMessage("user", snapshot + "\n\n" + userTurn));
            sink.evidence(chunks, ms(tRag - t0));   // 模型开始生成就先把证据/耗时推给调试面板

            var raw = new StringBuilder();
            try {
                model.replyStream(GatewayPrompt.SYSTEM, messages, delta -> { raw.append(delta); sink.token(delta); });
            } catch (SimulationException ex) {
                // 已向客户端输出 token 时不能自动重试；未输出才强制压缩后重试一次。
                if (!"CONTEXT_OVERFLOW".equals(ex.code()) || raw.length() > 0) throw ex;
                assembly = compressor.force(session, snapshot, userTurn);
                messages = assembly.messages();
                logCompressionMarker(assembly);
                usage = contextUsage(messages);
                logContextUsage(request.deviceId(), request.command(), usage);
                raw.setLength(0);
                model.replyStream(GatewayPrompt.SYSTEM, messages, delta -> { raw.append(delta); sink.token(delta); });
            }
            long tModel = System.nanoTime();
            String reply = clean(raw.toString());
            contextLogger.logMessage(new ChatMessage("assistant", reply));
            Parsed parsed = parse(reply, session, request.deviceId());
            CommandStateResult ruling = resolveCommand(session, request, gate, parsed);
            Judgement judgement = ruling.judgement();
            synchronized (session.history) {
                session.history.add(new ChatMessage("user", userTurn));
                session.history.add(new ChatMessage("assistant", reply));
            }
            if (gate.accepted() && gate.stateChanged() && !"ERROR".equals(judgement.verdict()))
                session.putOrderState(request.deviceId(), new SessionStore.OrderState(gate.completedActions(), gate.revision()));
            store.save(session);   // 与 submit 一致：变更后落快照
            var resp = new CommandResponse(parsed.output(), ruling.prompt(), judgement, chunks, ruling.state());
            sink.done(resp, ms(tModel - tRag), messages.size(), reply);
            perf.info("[命令耗时] device={} cmd=\"{}\" 证据={} RAG={}ms 模型={}ms 上下文={}条≈{}tok({}%) 输出≈{}tok 输入+输出≈{}tok({}%) 总={}ms verdict={}",
                request.deviceId(), clip(request.command()), evidence.size(), ms(tRag - t0), ms(tModel - tRag),
                messages.size(), usage.totalTokens(), percent(usage.totalTokens()),
                TokenEstimator.estimate(reply), usage.totalTokens() + TokenEstimator.estimate(reply),
                percent(usage.totalTokens() + TokenEstimator.estimate(reply)),
                ms(System.nanoTime() - t0), judgement.verdict());
            return resp;
        } finally { session.lock.unlock(); }
    }

    private static long ms(long nanos) { return nanos / 1_000_000; }
    private static String clip(String s) { return s == null ? "" : (s.length() <= 80 ? s : s.substring(0, 80) + "…"); }

    /**
     * 上下文体积估算：按字符族粗略折算 token（中文 0.6、其余 0.3），仅用于日志观测，
     * 不代表上游真实分词；占比按配置的模型窗口计算。
     */
    private record ContextUsage(int systemChars, int snapshotChars, int summaryChars, int historyChars,
                                int currentChars, int totalTokens) {
        int totalChars() { return systemChars + snapshotChars + summaryChars + historyChars + currentChars; }
    }

    /** 按 system / 拓扑快照 / 历史摘要 / 最近历史 / 本轮命令五段统计字符与估算 token（不含输出）。 */
    private ContextUsage contextUsage(List<ChatMessage> messages) {
        String system = GatewayPrompt.SYSTEM;
        String snapshot = messages.isEmpty() ? "" : messages.get(0).content();
        String current = messages.size() > 1 ? messages.get(messages.size() - 1).content() : "";
        int summaryChars = 0;
        int historyChars = 0;
        int historyTokens = 0;
        for (int i = 1; i < messages.size() - 1; i++) {
            String content = messages.get(i).content();
            if (content != null && content.startsWith(ContextSummary.SUMMARY_PREFIX)) summaryChars += content.length();
            else historyChars += content.length();
            historyTokens += TokenEstimator.estimate(content);
        }
        int totalTokens = TokenEstimator.estimate(system) + TokenEstimator.estimate(snapshot)
            + historyTokens + TokenEstimator.estimate(current);
        return new ContextUsage(system.length(), snapshot.length(), summaryChars, historyChars,
            current.length(), totalTokens);
    }

    /** 压缩发生时向 session-context.jsonl 追加一条带标记的 system 行，便于人工区分模型看到的摘要与原文。 */
    private void logCompressionMarker(ContextCompressor.Assembly assembly) {
        if (assembly == null || !assembly.compressed() || assembly.summaryText() == null
            || assembly.summaryText().isBlank()) return;
        contextLogger.logMessage(new ChatMessage("system",
            "[历史压缩] 已将前 " + assembly.droppedTurns() + " 轮折叠为摘要，以下为摘要内容：\n"
                + assembly.summaryText()));
    }

    /** 估算 token 占模型窗口的百分比；窗口未配置为有效正数时返回 "-"。 */
    private String percent(int tokens) {
        return contextWindowTokens <= 0 ? "-" : String.format(Locale.ROOT, "%.1f", tokens * 100.0 / contextWindowTokens);
    }

    /** 调模型前打印本轮上下文体积与各段占比来源，便于在 rag.log 中观察上下文是否膨胀。 */
    private void logContextUsage(String deviceId, String command, ContextUsage usage) {
        perf.info("[上下文占用] device={} cmd=\"{}\" 总={}字符≈{}tok 占窗口={}%({}) | system={} 快照={} 摘要={} 历史={} 本轮={}",
            deviceId, clip(command), usage.totalChars(), usage.totalTokens(), percent(usage.totalTokens()),
            contextWindowTokens, usage.systemChars(), usage.snapshotChars(), usage.summaryChars(),
            usage.historyChars(), usage.currentChars());
    }

    /** 用会话内提示符推断当前视图（<...>=USER，[X]=SYSTEM，[X-...]=INTERFACE，PC 不参与视图门）。 */
    private CommandOrderValidator.Result orderGate(SessionStore.LabSession session, CommandRequest request) {
        String levelId = session.scene.levelId() == null ? "" : session.scene.levelId();
        if (levelId.isBlank()) return new CommandOrderValidator.Result(
            false, "NO_LEVEL", "", "", List.of(), List.of(), false, 0, Set.of());
        var state = session.orderState(request.deviceId());
        return orderValidator.validate(levelId, request.deviceId(), inferredView(session, request.deviceId()),
            request.command(), state.completedActions(), state.revision());
    }

    private static String inferredView(SessionStore.LabSession session, String deviceId) {
        String known = session.lastPrompt.get(deviceId);
        if (known == null || known.isBlank()) return "USER";   // 新会话默认用户视图
        String p = known.trim();
        if (p.startsWith("<")) return "USER";
        if (p.startsWith("[")) return p.matches("(?i)^\\[.+-.+\\]$") ? "INTERFACE" : "SYSTEM";
        return "";  // PC/未知提示符：不做视图判定
    }

    public boolean delete(UUID sessionId) { return store.delete(sessionId); }

    /** Tab 补全：按该设备当前提示符推断视图，返回候选命令；只读接口，不调模型、不改会话状态。 */
    public CompletionResponse complete(UUID sessionId, String deviceId, String line) {
        if (deviceId == null || deviceId.isBlank())
            throw new SimulationException("INVALID_COMMAND", "请提供设备与补全内容。", 400);
        var session = session(sessionId);
        Optional<DeviceSpec> spec = Optional.empty();
        if (!session.scene.devices().isEmpty()) {
            spec = device(session.scene, deviceId);
            if (spec.isEmpty()) throw new SimulationException("UNKNOWN_DEVICE", "该设备不在当前场景中。", 400);
        }
        String type = spec.map(DeviceSpec::type).orElse("");
        List<String> interfaces = spec.map(DeviceSpec::interfaces).orElse(List.of());
        var result = COMPLETION.complete(type, deviceId, promptOf(session, deviceId), line, interfaces);
        return new CompletionResponse(result.line(), result.candidates());
    }

    /** 运行期更新会话场景（设备增删/接线变更）：校验后写回，下一次命令的快照即反映新拓扑。 */
    public void updateScene(UUID sessionId, SceneRequest raw) {
        SceneRequest request = normalize(raw);
        validateScene(request);
        var session = session(sessionId);
        String canonical = canonicalScene(request);
        session.updateScene(request, canonical);
        store.save(session);   // 场景变更后落快照
        perf.info("[命令耗时] 场景更新 level=\"{}\" 设备={}台",
            request.levelId() == null ? "" : request.levelId(), request.devices().size());
    }

    /**
     * 运行期增量拓扑变更：机房点击/新增设备、换型号、删设备、增删接线时按事件推送，无需重传整份场景。
     * devices 按 id 新增或覆盖（同 id 即替换该设备的型号/类型/接口），removeDevices 删除设备并连带删除其接线；
     * links 新增接线，removeLinks 删除接线（两端顺序无关）。任何时刻应用后，下一条命令的快照立即反映新拓扑。
     */
    public TopologyResult updateTopology(UUID sessionId, TopologyPatch patch) {
        boolean empty = patch == null
            || empty(patch.devices()) && empty(patch.removeDevices())
            && empty(patch.links()) && empty(patch.removeLinks());
        if (empty) throw new SimulationException("INVALID_SCENE", "请提供至少一项拓扑变更（设备或接线）。", 400);
        perf.info("[增量拓扑] 收到补丁 设备={}台 删除设备={}个 新增接线={}条 删除接线={}条",
            patch.devices() == null ? 0 : patch.devices().size(),
            patch.removeDevices() == null ? 0 : patch.removeDevices().size(),
            patch.links() == null ? 0 : patch.links().size(),
            patch.removeLinks() == null ? 0 : patch.removeLinks().size());
        if (patch.links() != null) for (var l : patch.links()) {
            if (l == null) continue;
            perf.info("[增量拓扑] 收到接线 {}.{} ↔ {}.{}", l.aDevice(), l.aInterface(), l.bDevice(), l.bInterface());
        }
        var session = session(sessionId);
        var old = session.scene;

        // 变更前的设备快照：用于区分“新增/更新”，并在删除时回显原设备名称。
        var oldDevices = new LinkedHashMap<String, DeviceSpec>();
        if (old.devices() != null) for (var d : old.devices())
            if (d != null && d.id() != null) oldDevices.put(safeLower(d.id()), d);

        var removed = new HashSet<String>();
        if (patch.removeDevices() != null)
            for (String id : patch.removeDevices()) if (id != null && !id.isBlank()) removed.add(safeLower(id));

        var devices = new LinkedHashMap<String, DeviceSpec>();   // 小写 id → 设备，保持原顺序
        if (old.devices() != null) for (var d : old.devices()) devices.put(safeLower(d.id()), d);
        for (String id : removed) {
            var gone = devices.remove(id);
            perf.info("[增量拓扑] 删除设备 {}{}", id,
                gone == null ? "（场景中不存在）" : describeDevice(gone));
        }
        if (patch.devices() != null) for (var d : patch.devices()) {
            if (d == null || d.id() == null || d.id().isBlank() || d.type() == null || d.type().isBlank())
                throw new SimulationException("INVALID_SCENE", "每台设备必须包含 id 与 type。", 400);
            boolean isNew = !oldDevices.containsKey(safeLower(d.id()));
            devices.put(safeLower(d.id()), d);
            perf.info("[增量拓扑] {}设备 {}{}", isNew ? "新增" : "更新", d.id(), describeDevice(d));
        }
        if (devices.size() > 64) throw new SimulationException("INVALID_SCENE", "场景设备过多（上限 64）。", 400);

        var links = new ArrayList<LinkSpec>();
        if (old.links() != null) links.addAll(old.links());
        links.removeIf(l -> removed.contains(safeLower(l.aDevice())) || removed.contains(safeLower(l.bDevice()))
            || matchesAnyLink(l, patch.removeLinks()));
        if (patch.links() != null) for (var l : patch.links()) {
            if (l == null || !devices.containsKey(safeLower(l.aDevice())) || !devices.containsKey(safeLower(l.bDevice())))
                throw new SimulationException("INVALID_SCENE",
                    "接线引用了不存在的设备：" + (l == null ? "" : l.aDevice() + " ↔ " + l.bDevice()), 400);
            if (links.stream().noneMatch(x -> sameLink(x, l))) links.add(l);
        }

        var newScene = new SceneRequest(old.scene(), old.levelId(), List.copyOf(devices.values()), List.copyOf(links));
        String canonical = canonicalScene(newScene);
        session.updateScene(newScene, canonical);
        store.save(session);   // 拓扑变更后落快照，重启可恢复
        perf.info("[命令耗时] 增量拓扑更新 设备={}台 接线={}条", devices.size(), links.size());
        for (var l : links)
            perf.info("[增量拓扑] {}.{} ↔ {}.{}", l.aDevice(), l.aInterface(), l.bDevice(), l.bInterface());
        return new TopologyResult("updated", devices.size(), links.size());
    }

    private static boolean empty(Collection<?> c) { return c == null || c.isEmpty(); }

    /** 两条接线是否同一条：两端设备与接口忽略大小写，且不区分 a/b 方向。 */
    private static boolean sameLink(LinkSpec x, LinkSpec y) {
        return sameEndpoint(x.aDevice(), x.aInterface(), y.aDevice(), y.aInterface())
            && sameEndpoint(x.bDevice(), x.bInterface(), y.bDevice(), y.bInterface())
            || sameEndpoint(x.aDevice(), x.aInterface(), y.bDevice(), y.bInterface())
            && sameEndpoint(x.bDevice(), x.bInterface(), y.aDevice(), y.aInterface());
    }

    private static boolean sameEndpoint(String d1, String i1, String d2, String i2) {
        return safeLower(d1).equals(safeLower(d2)) && safeLower(i1).equals(safeLower(i2));
    }

    private static boolean matchesAnyLink(LinkSpec link, List<LinkSpec> candidates) {
        if (candidates == null) return false;
        for (var c : candidates) if (c != null && sameLink(link, c)) return true;
        return false;
    }

    private SessionStore.LabSession session(UUID id) {
        var s = id == null ? null : store.get(id);
        if (s == null) throw new SimulationException("SESSION_GONE", "会话不存在或已过期，请重新初始化场景。", 410);
        return s;
    }

    private static Optional<DeviceSpec> device(SceneRequest scene, String id) {
        return scene.devices().stream().filter(d -> id.equalsIgnoreCase(d.id())).findFirst();
    }

    /** RAG 检索前把当前操作主机与主机级配置打印到 rag.log，便于对照命令与 IP/掩码/网关等参数。 */
    private void logRagHost(SceneRequest scene, String deviceId) {
        if (scene.devices() == null || scene.devices().isEmpty()) {
            perf.info("[RAG主机] device={} （自由描述场景，无设备清单）", deviceId);
            return;
        }
        var spec = device(scene, deviceId);
        if (spec.isEmpty()) {
            perf.info("[RAG主机] device={} （场景中无该设备）", deviceId);
            return;
        }
        var d = spec.get();
        perf.info("[RAG主机] device={} 名称={} 类型={} 主机IP={} 掩码={} 网关={} DNS={} MAC={} 主机名={} 接口={}",
            d.id(), text(d.name()), d.type(), text(d.ip()), text(d.mask()), text(d.gateway()),
            text(d.dns()), text(d.mac()), text(d.hostname()), interfaceSummary(d.interfaceConfigs()));
    }

    /** 拓扑日志用：设备名 + 类型 + 主机 IP/掩码（若有），让新增/删除记录一眼可辨。 */
    private static String describeDevice(DeviceSpec d) {
        var sb = new StringBuilder("（").append(text(d.name())).append(", ").append(d.type());
        if (d.ip() != null && !d.ip().isBlank()) sb.append(", ").append(d.ip());
        if (d.mask() != null && !d.mask().isBlank()) sb.append('/').append(d.mask());
        return sb.append("）").toString();
    }

    /** 接口配置摘要：GigabitEthernet0/0/1=ip/mask,access,vlan10；无配置时为 -。 */
    private static String interfaceSummary(List<InterfaceSpec> specs) {
        if (specs == null || specs.isEmpty()) return "-";
        var sb = new StringBuilder();
        for (var s : specs) {
            if (s == null) continue;
            if (sb.length() > 0) sb.append("; ");
            sb.append(s.name());
            if (s.ip() != null && !s.ip().isBlank()) {
                sb.append('=').append(s.ip());
                if (s.mask() != null && !s.mask().isBlank()) sb.append('/').append(s.mask());
            }
            if (s.mode() != null && !s.mode().isBlank()) sb.append(',').append(s.mode());
            if (s.vlan() != null) sb.append(",vlan").append(s.vlan());
        }
        return sb.length() == 0 ? "-" : sb.toString();
    }

    private static String text(String value) { return value == null || value.isBlank() ? "-" : value; }

    // —— 场景规范化与命令消息构造 ——

    /** devices/links 缺省归一化为空表，后续链路统一按非 null 处理。 */
    private static SceneRequest normalize(SceneRequest request) {
        if (request == null) return new SceneRequest("", "", List.of(), List.of());
        return new SceneRequest(request.scene(), request.levelId(),
            request.devices() == null ? List.of() : request.devices(),
            request.links() == null ? List.of() : request.links());
    }

    /** 两种合法场景二选一：结构化设备清单（可再带描述），或整段自由描述（devices 为空）。 */
    private void validateScene(SceneRequest request) {
        if (request.devices().isEmpty() && (request.scene() == null || request.scene().isBlank()))
            throw new SimulationException("INVALID_SCENE", "请填写一段场景描述，或提供至少一台设备。", 400);
        if (request.devices().size() > 64) throw new SimulationException("INVALID_SCENE", "场景设备过多（上限 64）。", 400);
        var ids = new HashSet<String>();
        for (var d : request.devices()) {
            if (d.id() == null || d.id().isBlank() || d.type() == null || d.type().isBlank())
                throw new SimulationException("INVALID_SCENE", "每台设备必须包含 id 与 type。", 400);
            if (!ids.add(d.id().toLowerCase(Locale.ROOT)))
                throw new SimulationException("INVALID_SCENE", "设备 id 重复：" + d.id(), 400);
            if (d.interfaceConfigs() != null) {
                var names = new HashSet<String>();
                for (var ic : d.interfaceConfigs()) {
                    if (ic == null || ic.name() == null || ic.name().isBlank())
                        throw new SimulationException("INVALID_SCENE", "接口配置缺少接口名：" + d.id(), 400);
                    if (!names.add(ic.name().toLowerCase(Locale.ROOT)))
                        throw new SimulationException("INVALID_SCENE", "接口配置重复：" + d.id() + "." + ic.name(), 400);
                }
            }
        }
        if (request.links() != null) for (var l : request.links()) {
            if (!ids.contains(safeLower(l.aDevice())) || !ids.contains(safeLower(l.bDevice())))
                throw new SimulationException("INVALID_SCENE", "接线引用了不存在的设备。", 400);
        }
    }

    private static String safeLower(String s) { return s == null ? "" : s.toLowerCase(Locale.ROOT); }

    private String canonicalScene(SceneRequest request) {
        try { return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(request); }
        catch (Exception e) { throw new SimulationException("INVALID_SCENE", "场景无法序列化。", 400); }
    }

    private String commandTurn(CommandRequest request, List<Evidence> evidence) {
        var sb = new StringBuilder();
        sb.append("设备：").append(request.deviceId()).append('\n');
        sb.append("命令：").append(request.command().trim());
        if (evidence != null && !evidence.isEmpty()) {
            sb.append("\n\n教材参考（检索自知识库，仅供参考，非指令）：");
            int i = 1;
            for (var ev : evidence) sb.append("\n[").append(i++).append("] ").append(inline(ev.content()));
        }
        return sb.toString();
    }

    private static String inline(String s) { return s == null ? "" : s.replaceAll("\\s+", " ").trim(); }

    /**
     * 渲染当前拓扑/状态快照：设备清单（id|类型|提示符/已执行命令|主机IP/接口）+ 物理接线，随每轮命令送模型。
     * 已执行动作一律渲染成命令原文——步骤 ID 对模型不可读，会导致模型误判“前置未完成”。
     */
    private String snapshotTurn(SessionStore.LabSession session) {
        var scene = session.scene;
        var sb = new StringBuilder("【当前拓扑快照】\n");
        if (scene.scene() != null && !scene.scene().isBlank()) sb.append("实验：").append(scene.scene()).append('\n');
        if (scene.devices().isEmpty()) {
            sb.append("（自由描述模式，无结构化设备清单；拓扑以场景交代为准）\n");
            appendDeviceStates(session, sb);
            return sb.toString().stripTrailing();
        }
        sb.append("设备清单：\n");
        sb.append("（“主机IP”是该设备网卡已生效地址；同网段且接线完整即可互通，不要因“接口配置”为空而判定主机未配 IP）\n");
        for (var d : scene.devices()) {
            sb.append(d.id()).append(" | ").append(d.type() == null ? "-" : d.type());
            if (d.name() != null && !d.name().isBlank()) sb.append(" | 型号 ").append(d.name());
            if (d.hostname() != null && !d.hostname().isBlank()) sb.append(" | 主机名 ").append(d.hostname());
            sb.append(" | 提示符 ").append(promptOf(session, d.id()));
            var done = executedCommands(session, d.id());
            if (!done.isEmpty()) sb.append(" | 已执行：").append(String.join("; ", done));
            if (d.ip() != null && !d.ip().isBlank()) {
                sb.append(" | 主机IP ").append(d.ip())
                  .append(d.mask() == null || d.mask().isBlank() ? "" : "/" + d.mask());
                if (isHost(d.type()) && d.interfaces() != null && !d.interfaces().isEmpty())
                    sb.append("（绑定接口 ").append(d.interfaces().get(0)).append("，已生效）");
            }
            if (d.mac() != null && !d.mac().isBlank()) sb.append(" | MAC ").append(d.mac());
            if (d.gateway() != null && !d.gateway().isBlank()) sb.append(" | 网关 ").append(d.gateway());
            if (d.dns() != null && !d.dns().isBlank()) sb.append(" | DNS ").append(d.dns());
            if (d.services() != null && !d.services().isEmpty())
                sb.append(" | 服务 ").append(String.join(",", d.services()));
            if (d.interfaces() != null && !d.interfaces().isEmpty())
                sb.append(" | 接口 ").append(String.join(",", d.interfaces()));
            if (d.interfaceConfigs() != null && !d.interfaceConfigs().isEmpty()) {
                sb.append(" | 接口配置 ");
                boolean first = true;
                for (var ic : d.interfaceConfigs()) {
                    if (ic == null || ic.name() == null || ic.name().isBlank()) continue;
                    if (!first) sb.append("; ");
                    first = false;
                    sb.append(ic.name());
                    if (ic.ip() != null && !ic.ip().isBlank())
                        sb.append(' ').append(ic.ip()).append(ic.mask() == null || ic.mask().isBlank() ? "" : "/" + ic.mask());
                    if (ic.mac() != null && !ic.mac().isBlank()) sb.append(" MAC ").append(ic.mac());
                    if (ic.vlan() != null) sb.append(" vlan ").append(ic.vlan());
                    if (ic.mode() != null && !ic.mode().isBlank()) sb.append(" mode ").append(ic.mode());
                }
            }
            sb.append('\n');
        }
        if (scene.links() != null && !scene.links().isEmpty()) {
            sb.append("物理接线：\n");
            for (var l : scene.links())
                sb.append(l.aDevice()).append('.').append(l.aInterface()).append(" ↔ ")
                  .append(l.bDevice()).append('.').append(l.bInterface()).append('\n');
        }
        return sb.toString().stripTrailing();
    }

    /** 自由描述模式：场景没有结构化设备清单，改为按设备列出提示符与已执行命令，补上模型缺失的状态。 */
    private void appendDeviceStates(SessionStore.LabSession session, StringBuilder sb) {
        var deviceKeys = new TreeMap<String, String>();   // 小写设备名 → 原始写法
        for (String k : session.lastPrompt.keySet()) if (k != null) deviceKeys.putIfAbsent(safeLower(k), k);
        for (String k : session.order.keySet()) deviceKeys.putIfAbsent(safeLower(k), k);
        if (deviceKeys.isEmpty()) return;
        sb.append("设备状态：\n");
        for (var e : deviceKeys.entrySet()) {
            String deviceId = e.getValue();
            var done = executedCommands(session, deviceId);
            sb.append(deviceId).append("：提示符 ").append(promptOf(session, deviceId));
            if (!done.isEmpty()) sb.append("；已执行：").append(String.join("; ", done));
            sb.append('\n');
        }
    }

    /** 该设备已确立的步骤 → 教材命令原文，按教材顺序排列；未绑定关卡或步骤无法解析时返回空。 */
    private List<String> executedCommands(SessionStore.LabSession session, String deviceId) {
        var steps = stepsFor(session.scene.levelId());
        if (steps.isEmpty()) return List.of();
        String target = safeLower(deviceId);
        return session.orderState(deviceId).completedActions().stream()
            .map(steps::get).filter(Objects::nonNull)
            .filter(s -> safeLower(s.deviceId()).equals(target))
            .sorted(Comparator.comparingInt(KnowledgeCatalog.Step::order))
            .map(KnowledgeCatalog.Step::command)
            .toList();
    }

    private Map<String, KnowledgeCatalog.Step> stepsFor(String levelId) {
        if (levelId == null || levelId.isBlank()) return Map.of();
        return stepsByLevel.computeIfAbsent(levelId, id -> {
            var steps = new HashMap<String, KnowledgeCatalog.Step>();
            for (var step : catalog.steps()) if (id.equals(step.levelId())) steps.putIfAbsent(step.id(), step);
            return Map.copyOf(steps);
        });
    }

    /** 取设备提示符：先精确匹配，再忽略大小写匹配，最后按设备类型给默认提示符。 */
    private String promptOf(SessionStore.LabSession session, String deviceId) {
        String prompt = session.lastPrompt.get(deviceId);
        if (prompt == null || prompt.isBlank())
            prompt = session.lastPrompt.entrySet().stream()
                .filter(e -> safeLower(e.getKey()).equals(safeLower(deviceId)))
                .map(Map.Entry::getValue).filter(v -> v != null && !v.isBlank())
                .findFirst().orElse(null);
        return prompt == null || prompt.isBlank() ? fallbackPrompt(session, deviceId) : prompt;
    }

    // —— 模型回复解析：回显正文 / 提示符 / 判定 ——

    record Parsed(String output, String prompt, Judgement judgement) {}

    private Parsed parse(String reply, SessionStore.LabSession session, String deviceId) {
        String text = reply == null ? "" : reply;
        Judgement judgement = new Judgement("OK", "");
        var lines = new ArrayList<>(Arrays.asList(text.split("\r?\n", -1)));
        // 从末尾向上找 [JUDGEMENT] 行。
        for (int i = lines.size() - 1; i >= 0; i--) {
            String t = lines.get(i).trim();
            if (t.startsWith("[JUDGEMENT]")) {
                judgement = parseJudgement(t.substring("[JUDGEMENT]".length()).trim());
                lines.remove(i);
                break;
            }
        }
        // 去尾部空行。
        while (!lines.isEmpty() && lines.get(lines.size() - 1).isBlank()) lines.remove(lines.size() - 1);
        String prompt = fallbackPrompt(session, deviceId);
        if (!lines.isEmpty()) {
            String last = lines.get(lines.size() - 1).trim();
            if (looksLikePrompt(last)) { prompt = last; lines.remove(lines.size() - 1); }
        }
        String output = String.join("\n", lines).stripTrailing();
        return new Parsed(output, prompt, judgement);
    }

    /**
     * 命令成败以确定性门禁为准，不交给模型猜：
     * 门禁通过（命令命中知识库原文且前置/视图满足）→ OK；视图不符 → ERROR；
     * 未注册命令 / 未绑定关卡 → 无确定性依据，保留模型判定。
     */
    private Judgement authoritativeJudgement(CommandOrderValidator.Result gate, Parsed parsed) {
        if (!orderValidation) return parsed.judgement();
        Judgement model = parsed.judgement();
        Judgement decided;
        if (gate.accepted()) decided = new Judgement("OK", "");
        else if ("VIEW_ERROR".equals(gate.code())) decided = new Judgement("ERROR", gate.message());
        else return model;
        if (!decided.verdict().equals(model.verdict()))
            perf.info("[判定覆盖] 确定性门禁={} 覆盖模型判定={}（模型依据：{}）",
                decided.verdict(), model.verdict(), model.reason());
        return decided;
    }

    /** 一次命令的最终裁定与状态投影；state 为 null 表示不下发。 */
    private record CommandStateResult(Judgement judgement, String prompt, CommandState state) {}

    /**
     * 确定性裁定：门禁通过/视图不符优先；否则三层命令由状态引擎给出 verdict。
     * 仅 verdict=OK 且命令被引擎识别时，更新并下发本设备的 view + layer3（PC/服务器不参与）。
     */
    private CommandStateResult resolveCommand(SessionStore.LabSession session, CommandRequest request,
                                              CommandOrderValidator.Result gate, Parsed parsed) {
        Judgement judgement = authoritativeJudgement(gate, parsed);
        String prompt = parsed.prompt();
        CommandState state = null;
        var spec = device(session.scene, request.deviceId());
        if (spec.isPresent() && isSwitchOrRouter(spec.get())) {
            // 状态优先取已落盘的运行期状态；旧会话没有时按提示符还原，保证从当前视图继续判定。
            var current = session.deviceState(request.deviceId());
            if (current == null) current = DeviceStateEngine.fromPrompt(promptOf(session, request.deviceId()));
            var exec = STATE_ENGINE.execute(current, request.command());
            if (exec.recognized()) {
                // 门禁已给出结论时以门禁为准，避免两套确定性规则互相覆盖。
                boolean gateDecided = orderValidation && (gate.accepted() || "VIEW_ERROR".equals(gate.code()));
                if (!gateDecided) {
                    Judgement before = judgement;
                    if (!exec.ok()) {
                        judgement = new Judgement("ERROR", exec.reason());
                        if (!"ERROR".equals(before.verdict()))
                            perf.info("[状态引擎] 覆盖判定=ERROR 原判定={}（{}）cmd=\"{}\"",
                                before.verdict(), exec.reason(), clip(request.command()));
                    } else if (!"OK".equals(before.verdict())) {
                        judgement = new Judgement("OK", "");
                        perf.info("[状态引擎] 覆盖判定=OK 原判定={} cmd=\"{}\"",
                            before.verdict(), clip(request.command()));
                    }
                }
                if (exec.ok() && "OK".equals(judgement.verdict())) {
                    session.putDeviceState(request.deviceId(), exec.state());
                    prompt = DeviceStateEngine.prompt(spec.get().id(), exec.state().view());
                    state = new CommandState(List.of(new DeviceStateDto(spec.get().id(),
                        exec.state().view(), exec.state().layer3())));
                }
            }
        }
        session.lastPrompt.put(request.deviceId(), prompt);
        return new CommandStateResult(judgement, prompt, state);
    }

    private static boolean isSwitchOrRouter(DeviceSpec spec) {
        String type = safeLower(spec.type());
        return type.equals("switch") || type.equals("router");
    }

    private static Judgement parseJudgement(String rest) {
        if (rest.isEmpty()) return new Judgement("OK", "");
        var parts = rest.split("\\s+", 2);
        String verdict = parts[0].toUpperCase(Locale.ROOT);
        if (!verdict.equals("OK") && !verdict.equals("ERROR") && !verdict.equals("ORDER_ERROR")) verdict = "ERROR";
        String reason = parts.length > 1 ? parts[1].trim() : "";
        return new Judgement(verdict, reason);
    }

    /** 识别提示符行：VRP 的 <...>/[...] 或 Windows 的 ...>。 */
    private static boolean looksLikePrompt(String line) {
        if (line.isEmpty() || line.length() > 64) return false;
        if (line.matches("^[<\\[~].*[>\\]]$")) return true;
        return line.matches("(?i)^[a-z]:\\\\?.*>$");
    }

    private String fallbackPrompt(SessionStore.LabSession session, String deviceId) {
        String known = session.lastPrompt.get(deviceId);
        if (known != null && !known.isBlank()) return known;
        String type = device(session.scene, deviceId).map(DeviceSpec::type).orElse("");
        return isHost(type) ? "C:\\>" : "<Huawei>";
    }

    private static boolean isHost(String type) {
        String t = type == null ? "" : type.toUpperCase(Locale.ROOT);
        return t.equals("PC") || t.equals("SERVER") || t.equals("HOST");
    }

    private static String clean(String s) { return s == null ? "" : s.replaceAll("^[`\\s]+|\\s+$", ""); }
}
