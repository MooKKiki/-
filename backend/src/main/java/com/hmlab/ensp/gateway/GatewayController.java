package com.hmlab.ensp.gateway;

import com.hmlab.ensp.gateway.GatewayTypes.*;
import com.hmlab.ensp.simulation.SimulationException;
import com.hmlab.ensp.workbench.KnowledgeCatalog;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 大模型中间层对外接口，供虚拟设备机房调用：
 * GET    /api/gateway/levels                        可选关卡列表（前端下拉栏/机房选关）
 * POST   /api/gateway/sessions                      初始化场景（设备清单+接线）
 * POST   /api/gateway/sessions/{id}/scene           运行期更新场景（全量替换设备/接线）
 * POST   /api/gateway/sessions/{id}/topology        运行期增量拓扑变更（机房点击设备/换型号/增删设备与接线）
 * POST   /api/gateway/sessions/{id}/commands        提交某台设备的一行命令（机房生产，非流式）
 * GET    /api/gateway/sessions/{id}/completions      Tab 补全（按设备当前视图返回候选，只读不调模型）
 * POST   /api/gateway/sessions/{id}/commands/stream 同上但以 SSE 流式推送（仅供 gateway.html 调试）
 * DELETE /api/gateway/sessions/{id}                 机房换场景/退出时清理
 * 该前缀不在登录拦截范围内（AuthWebConfiguration 仅拦截 /api/lab/**），MVP 免登录。
 */
@RestController
@RequestMapping("/api/gateway")
public class GatewayController {
    private final GatewayService service;
    private final KnowledgeCatalog catalog;
    /** 流式调试端专用线程池：模型生成期间不占用 servlet 请求线程；daemon 不阻止 JVM 退出。 */
    private final ExecutorService streamPool = Executors.newCachedThreadPool(r -> {
        Thread t = new Thread(r, "gateway-sse"); t.setDaemon(true); return t;
    });
    public GatewayController(GatewayService service, KnowledgeCatalog catalog) {
        this.service = service; this.catalog = catalog;
    }

    /** 关卡下拉数据：来自知识库发布物 levels.json，与 RAG/顺序校验同源。 */
    @GetMapping("/levels")
    public List<Map<String, String>> levels() {
        return catalog.levels().stream()
            .map(l -> Map.of("id", l.id(), "title", l.title(), "projectId", l.projectId() == null ? "" : l.projectId()))
            .toList();
    }

    @PostMapping("/sessions")
    public SessionAck createSession(@RequestBody SceneRequest request) { return service.createSession(request); }

    @PostMapping("/sessions/{sessionId}/scene")
    public ResponseEntity<Map<String, String>> updateScene(@PathVariable UUID sessionId, @RequestBody SceneRequest request) {
        service.updateScene(sessionId, request);
        return ResponseEntity.ok(Map.of("status", "updated"));
    }

    /**
     * 增量拓扑变更（机房运行期专用）：学生中途新增设备、更换型号、删除设备、增删接线时推一条补丁，
     * 不必重传整份场景。设备按 id 新增/覆盖，接线按两端增删；应用后下一条命令的拓扑快照立即生效。
     */
    @PostMapping("/sessions/{sessionId}/topology")
    public TopologyResult updateTopology(@PathVariable UUID sessionId, @RequestBody TopologyPatch patch) {
        return service.updateTopology(sessionId, patch);
    }

    @PostMapping("/sessions/{sessionId}/commands")
    public CommandResponse submit(@PathVariable UUID sessionId, @RequestBody CommandRequest request) {
        return service.submit(sessionId, request);
    }

    /**
     * Tab 补全（机房生产可用）：按该设备当前提示符推断视图，返回候选命令。
     * 只读接口，不请求大模型、不推进会话状态；终端对学生本次输入做本地回显即可。
     * GET /sessions/{id}/completions?deviceId=S1&line=int+vl
     */
    @GetMapping("/sessions/{sessionId}/completions")
    public CompletionResponse complete(@PathVariable UUID sessionId,
                                       @RequestParam(defaultValue = "") String deviceId,
                                       @RequestParam(defaultValue = "") String line) {
        return service.complete(sessionId, deviceId, line);
    }

    /**
     * 流式提交（SSE）：仅供 gateway.html 联调使用。事件：
     *   meta  — {evidence:[...], ragMs}  RAG 召回与耗时（模型开始前推）
     *   token — {t:"..."}              模型原始增量（含尾部提示符/[JUDGEMENT]）
     *   done  — {output,prompt,judgement,evidence,modelMs,contextCount,raw}  最终解析结果 + 调试附加
     *   error — {code,message}         异常
     * 机房生产不调此端，仍用上方非流式 /commands。
     */
    @PostMapping(value = "/sessions/{sessionId}/commands/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter submitStream(@PathVariable UUID sessionId, @RequestBody CommandRequest request) {
        SseEmitter emitter = new SseEmitter(180_000L);
        streamPool.execute(() -> {
            try {
                service.submitStream(sessionId, request, new GatewayService.StreamSink() {
                    public void evidence(List<RagChunk> chunks, long ragMs) {
                        send(emitter, "meta", Map.of("evidence", chunks, "ragMs", ragMs));
                    }
                    public void token(String delta) {
                        send(emitter, "token", Map.of("t", delta));
                    }
                    public void done(CommandResponse resp, long modelMs, int contextCount, String raw) {
                        var done = new LinkedHashMap<String, Object>();
                        done.put("output", nz(resp.output()));
                        done.put("prompt", nz(resp.prompt()));
                        done.put("judgement", resp.judgement());
                        done.put("evidence", resp.evidence());
                        done.put("modelMs", modelMs);
                        done.put("contextCount", contextCount);
                        done.put("raw", nz(raw));
                        if (resp.state() != null) done.put("state", resp.state());
                        send(emitter, "done", done);
                    }
                });
                emitter.complete();
            } catch (SimulationException ex) {
                send(emitter, "error", Map.of("code", ex.code(), "message", nz(ex.getMessage())));
                emitter.complete();
            } catch (Exception ex) {
                send(emitter, "error", Map.of("code", "INTERNAL", "message", nz(ex.getMessage())));
                emitter.complete();
            }
        });
        return emitter;
    }

    private static String nz(String s) { return s == null ? "" : s; }
    private static void send(SseEmitter emitter, String event, Object data) {
        try { emitter.send(SseEmitter.event().name(event).data(data, MediaType.APPLICATION_JSON)); }
        catch (IOException | IllegalStateException ignored) { /* 客户端已断开，忽略 */ }
    }

    @DeleteMapping("/sessions/{sessionId}")
    public ResponseEntity<Map<String, String>> delete(@PathVariable UUID sessionId) {
        return service.delete(sessionId)
            ? ResponseEntity.ok(Map.of("status", "deleted"))
            : ResponseEntity.status(410).body(Map.of("code", "SESSION_GONE", "message", "会话不存在或已过期。"));
    }

    @ExceptionHandler(SimulationException.class)
    ResponseEntity<Map<String, String>> failure(SimulationException ex) {
        return ResponseEntity.status(ex.status()).body(Map.of("code", ex.code(), "message", ex.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<Map<String, String>> invalid() {
        return ResponseEntity.badRequest().body(Map.of("code", "INVALID_REQUEST", "message", "请求格式无效，请检查字段。"));
    }
}
