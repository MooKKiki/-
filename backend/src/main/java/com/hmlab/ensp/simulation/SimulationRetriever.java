package com.hmlab.ensp.simulation;

import com.hmlab.ensp.workbench.KnowledgeCatalog;
import com.hmlab.ensp.workbench.KnowledgeCatalog.Chunk;
import com.hmlab.ensp.workbench.LocalVectorStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.util.*;
import java.util.regex.*;
import static com.hmlab.ensp.simulation.SimulationTypes.State;

/**
 * AI 仿真终端的知识库检索器：关卡绑定 + BM25/向量二路召回 + RRF 融合。
 * 语料复用 KnowledgeCatalog 已产出的 chunks，加载期派生 BM25 语料与父块索引。
 * 路由策略：命令类查询只走 BM25（省掉一次 embedding 往返）；自然语言提问或
 * BM25 零命中时才叠加向量路，两路结果用 RRF 融合后做父块去重与 small-to-big 扩块。
 */
@Component
public class SimulationRetriever {
    /** RAG 检索分阶段耗时埋点日志，与终端命令链路共用同一 logger 便于对照。 */
    private static final Logger perf = LoggerFactory.getLogger("com.hmlab.ensp.perf");
    public record Evidence(String id, String content, String source, String type, String reviewStatus, double score) {}

    // —— 可调参数：默认值集中常量，Spring 装配时由 gateway.retrieval.* 配置覆盖 ——
    private static final double K1 = 1.5, B = 0.75;
    private static final int RRF_K = 60;
    private static final double VECTOR_WEIGHT = 0.7; // 向量路相对 BM25 的 RRF 权重
    private static final int MIN_CHUNK_CHARS = 40;   // 低于此长度的块不进检索索引
    private static final int DEFAULT_TOP_K = 3;         // 最多注入证据块数
    private static final int DEFAULT_CHAR_BUDGET = 700; // 所有证据合并字符预算
    private static final int BLOCK_CAP = 300;           // 单块扩块后最大字符

    private final boolean vectorEnabled;
    private final int topK;
    private final int charBudget;

    private static final Pattern BLOCK = Pattern.compile("正文块\\s*(\\d+)");
    private static final Pattern QUESTION = Pattern.compile("为什么|怎么|如何|作用|含义|什么是|区别|原因|是否|能否|[?？]");
    private static final Pattern TOKEN = Pattern.compile("[a-z0-9]+(?:[./-][a-z0-9]+)*|[\\p{IsHan}]{1,2}");
    private static final Pattern IFACE_ABBREV = Pattern.compile("(?i)\\b(g|ge)(?=\\d)");
    private static final Pattern ETH_ABBREV = Pattern.compile("(?i)\\b(e|eth)(?=\\d)");
    /** VRP 命令缩写 → 全称；索引与查询两侧同时归一化，保证 BM25 对称匹配。 */
    private static final Map<String, String> CMD_ALIASES = Map.of(
        "sys", "system-view", "disp", "display", "dis", "display", "int", "interface", "conf", "configuration");

    private final KnowledgeCatalog catalog;
    private final EmbeddingClient embeddingClient;
    private final List<Indexed> index = new ArrayList<>();
    private final Map<String, Chunk> byId = new HashMap<>();
    private final Map<String, Integer> docFreq = new HashMap<>();
    private final Map<String, List<Chunk>> blocks = new LinkedHashMap<>();
    private final double avgLen;

    private record Indexed(Chunk chunk, Map<String, Integer> termCount, int len, String blockKey) {}

    /** 测试与直连用法：保持默认配置（向量路开启、top-k=3、预算 700）。 */
    public SimulationRetriever(KnowledgeCatalog catalog) {
        this(catalog, null, true, DEFAULT_TOP_K, DEFAULT_CHAR_BUDGET);
    }

    public SimulationRetriever(KnowledgeCatalog catalog, boolean vectorEnabled, int topK, int charBudget) {
        this(catalog, null, vectorEnabled, topK, charBudget);
    }

    @Autowired
    public SimulationRetriever(KnowledgeCatalog catalog, EmbeddingClient embeddingClient,
            @Value("${gateway.retrieval.vector-enabled:true}") boolean vectorEnabled,
            @Value("${gateway.retrieval.top-k:3}") int topK,
            @Value("${gateway.retrieval.char-budget:700}") int charBudget) {
        this.catalog = catalog;
        this.embeddingClient = embeddingClient;
        this.vectorEnabled = vectorEnabled;
        this.topK = Math.max(1, topK);
        this.charBudget = Math.max(120, charBudget);
        // 入索引前过滤噪声：冲突资料与极短块保留在发布物中，但不参与召回。
        int idCounter = 0;
        long totalLen = 0;
        for (Chunk c : catalog.chunks()) {
            if ("conflict".equals(c.reviewStatus())) continue;
            if (charLen(c) < MIN_CHUNK_CHARS) continue;
            byId.put(c.id(), c);
            String blockKey = blockKey(c, idCounter++);
            blocks.computeIfAbsent(blockKey, k -> new ArrayList<>()).add(c);
            Map<String, Integer> tc = new HashMap<>();
            for (String t : tokenize(c.content() + " " + String.join(" ", c.commands() == null ? List.of() : c.commands())
                    + " " + String.join(" ", c.entities() == null ? List.of() : c.entities())))
                tc.merge(t, 1, Integer::sum);
            int len = Math.max(1, tc.values().stream().mapToInt(Integer::intValue).sum());
            index.add(new Indexed(c, tc, len, blockKey));
            totalLen += len;
            for (String t : tc.keySet()) docFreq.merge(t, 1, Integer::sum);
        }
        this.avgLen = index.isEmpty() ? 1 : (double) totalLen / index.size();
    }

    private static int charLen(Chunk c) {
        if (c.charLen() != null) return c.charLen();
        return c.content() == null ? 0 : c.content().length();
    }

    /** 父块键：v2 直接用 parentId；v1 仍按 source 里的“正文块 N”回退。 */
    private String blockKey(Chunk c, int seq) {
        if (c.parentId() != null && !c.parentId().isBlank()) return c.parentId();
        if (c.blockId() != null) return c.levelId() + ":b" + c.blockId();
        Matcher m = c.source() == null ? null : BLOCK.matcher(c.source());
        if (m != null && m.find()) return c.levelId() + ":b" + m.group(1);
        return c.levelId() + ":s" + seq + ":" + c.id();
    }

    /** 命令缩写归一化：g0/0/0 → GigabitEthernet0/0/0，sys → system-view。 */
    static String normalizeAliases(String value) {
        if (value == null) return "";
        String text = IFACE_ABBREV.matcher(value).replaceAll("GigabitEthernet");
        text = ETH_ABBREV.matcher(text).replaceAll("Ethernet");
        for (var entry : CMD_ALIASES.entrySet()) {
            text = text.replaceAll("(?i)\\b" + entry.getKey() + "\\b", entry.getValue());
        }
        return text;
    }

    private static List<String> tokenize(String value) {
        var out = new ArrayList<String>();
        if (value == null) return out;
        Matcher m = TOKEN.matcher(normalizeAliases(value).toLowerCase(Locale.ROOT));
        while (m.find()) out.add(m.group());
        return out;
    }

    /** 对外检索入口（仿真终端）：从状态推导当前视图后检索。 */
    public List<Evidence> retrieve(String levelId, String focusDevice, State state, String command) {
        return retrieve(levelId, focusDevice, state == null ? null : state.view(), command);
    }

    /** 对外检索入口（工作台）：仅依赖视图字符串，不耦合仿真终端的 State 类型。 */
    public List<Evidence> retrieve(String levelId, String focusDevice, String view, String command) {
        long t0 = System.nanoTime();
        // 入口埋点：无论后续是否短路，开始/结束必成对打印，避免“静默无日志”难排查。
        perf.info("[RAG开始] level=\"{}\" focusDevice=\"{}\" view={} cmd=\"{}\"",
            levelId == null ? "" : levelId, focusDevice == null ? "" : focusDevice, view, abbrev(command));
        if (levelId == null || levelId.isBlank() || command == null || command.isBlank()) {
            perf.info("[RAG结束] 跳过检索（未绑定关卡或空命令），未执行召回 总耗时={}ms", ms(System.nanoTime() - t0));
            return List.of();
        }
        String q = command.trim();
        var queryTerms = new LinkedHashSet<>(tokenize(q));
        if (queryTerms.isEmpty()) {
            perf.info("[RAG结束] 跳过检索（命令无法分词） 总耗时={}ms", ms(System.nanoTime() - t0));
            return List.of();
        }

        // Stage A：共享硬过滤。关卡永远不能跨域。
        List<Indexed> cands = scope(index, levelId, focusDevice);
        long tScope = System.nanoTime();

        // Stage B：BM25 为主路；提问类或 BM25 零命中时才叠加向量路。
        var lexical = rank(cands, d -> bm25(d, queryTerms));
        boolean question = QUESTION.matcher(command).find();
        List<LocalVectorStore.Hit> vectorHits = List.of();
        if (vectorEnabled && (question || lexical.isEmpty())) {
            var allowedIds = cands.stream().map(d -> d.chunk().id()).collect(java.util.stream.Collectors.toSet());
            vectorHits = vectorHits(q, allowedIds);
        }
        var fused = new HashMap<String, Double>();
        addRrf(fused, lexical, 1.0);
        // 命令类查询默认不向量化：一次 embedding 往返约 170ms，收益低于延迟成本。
        String route = question ? "BM25+向量(提问)" : (lexical.isEmpty() ? "BM25空→向量" : "仅BM25(命令)");
        for (int i = 0; i < vectorHits.size(); i++)
            fused.merge(vectorHits.get(i).id(), VECTOR_WEIGHT / (RRF_K + i + 1), Double::sum);
        record Scored(Chunk chunk, double score) {}
        var scoredList = new ArrayList<Scored>();
        for (var entry : fused.entrySet()) {
            Chunk chunk = byId.get(entry.getKey());
            if (chunk != null) scoredList.add(new Scored(chunk, entry.getValue()));
        }
        scoredList.sort((a, b) -> {
            int byScore = Double.compare(b.score(), a.score());
            return byScore != 0 ? byScore : a.chunk().id().compareTo(b.chunk().id());
        });
        var scored = List.copyOf(scoredList);
        long tScore = System.nanoTime();

        // Stage D：按父块去重，top-k 与字符预算，仅对胜者做 small-to-big 扩块
        var used = new HashSet<String>();
        var out = new ArrayList<Evidence>();
        int budget = charBudget;
        for (var s : scored) {
            if (out.size() >= topK) break;
            String bk = blockKeyOf(s.chunk());
            if (!used.add(bk)) continue;
            String expanded = expandBlock(bk, s.chunk(), budget, q);
            if (expanded.isBlank()) continue;
            // 逐条打印最终入选证据的 chunk 明细，便于在 IDE 终端回看召回质量。
            var c = s.chunk();
            perf.info("[RAG证据] #{} chunkId={} RRF分={} 类型={} 审核={} 设备={} 来源={} 扩块后={}字 正文预览=\"{}\"",
                out.size() + 1, c.id(), String.format("%.4f", s.score()), c.type(), c.reviewStatus(),
                c.deviceId() == null || c.deviceId().isEmpty() ? "(关卡级)" : c.deviceId(), c.source(), expanded.length(), preview(c.content()));
            budget -= expanded.length();
            if (budget <= 0 && out.size() >= 1) { out.add(toEvidence(s.chunk(), expanded, s.score())); break; }
            out.add(toEvidence(s.chunk(), expanded, s.score()));
        }
        long tEnd = System.nanoTime();
        perf.info("[RAG结束] 证据={} 总耗时={}ms", out.size(), ms(tEnd - t0));
        perf.info("[耗时] RAG检索 level={} view={} cmd=\"{}\" 路由={} 作用域过滤={}ms(候选{}) 二路召回/RRF={}ms(BM25 {}条/向量 {}条) 融合={}条 扩块与预算={}ms(命中{}) 总耗时={}ms",
            levelId, view, abbrev(q), route, (tScope - t0) / 1_000_000, cands.size(), (tScore - tScope) / 1_000_000,
            lexical.size(), vectorHits.size(), scored.size(), (tEnd - tScore) / 1_000_000, out.size(), (tEnd - t0) / 1_000_000);
        return out;
    }

    /** 向量路：v1 本地哈希直接算；v2 调用远程 embedding 后查库，失败静默降级。 */
    private List<LocalVectorStore.Hit> vectorHits(String query, Set<String> allowedIds) {
        LocalVectorStore store = catalog.vectorStore();
        if (!store.available() || allowedIds.isEmpty()) return List.of();
        if (store.localHash()) return store.search(query, allowedIds, allowedIds.size());
        if (embeddingClient == null || !embeddingClient.configured()) return List.of();
        return embeddingClient.embed(query)
            .filter(vector -> vector.length == store.dimension())
            .map(vector -> store.search(vector, allowedIds, allowedIds.size(), 0.0))
            .orElse(List.of());
    }

    private static long ms(long nanos) { return nanos / 1_000_000; }

    private static String abbrev(String s) { return SimulationCommandLog.command(s); }

    /** 日志预览：折叠空白并截断，单条证据正文最多展示 80 字。 */
    private static String preview(String text) {
        String flat = text == null ? "" : text.replaceAll("\\s+", " ").trim();
        return flat.length() <= 80 ? flat : flat.substring(0, 80) + "…";
    }

    private List<Indexed> scope(List<Indexed> src, String levelId, String focusDevice) {
        var res = new ArrayList<Indexed>();
        for (var d : src) {
            Chunk c = d.chunk();
            if (!c.levelId().equals(levelId)) continue;
            if (c.deviceId() != null && !c.deviceId().isEmpty() && focusDevice != null && !focusDevice.isEmpty()
                    && !c.deviceId().equalsIgnoreCase(focusDevice)) continue;
            res.add(d);
        }
        return res;
    }

    private interface ScoreFunction { double score(Indexed indexed); }
    private List<Indexed> rank(List<Indexed> candidates, ScoreFunction scorer) {
        var ranked = new ArrayList<Indexed>();
        for (Indexed candidate : candidates) {
            if (scorer.score(candidate) > 0) ranked.add(candidate);
        }
        ranked.sort((a, b) -> {
            int byScore = Double.compare(scorer.score(b), scorer.score(a));
            return byScore != 0 ? byScore : a.chunk().id().compareTo(b.chunk().id());
        });
        return ranked;
    }
    private void addRrf(Map<String, Double> fused, List<Indexed> ranked, double weight) {
        for (int i = 0; i < ranked.size(); i++)
            fused.merge(ranked.get(i).chunk().id(), weight / (RRF_K + i + 1), Double::sum);
    }

    private double bm25(Indexed d, Set<String> queryTerms) {
        double score = 0, n = index.size();
        for (String t : queryTerms) {
            Integer tf = d.termCount().get(t);
            if (tf == null || tf == 0) continue;
            int df = docFreq.getOrDefault(t, 0);
            double idf = Math.log(1 + (n - df + 0.5) / (df + 0.5));
            score += idf * (tf * (K1 + 1)) / (tf + K1 * (1 - B + B * d.len() / avgLen));
        }
        return score;
    }

    private String blockKeyOf(Chunk c) {
        return blockKey(c, 0);
    }

    /** small-to-big：从命中块开始按父块顺序补齐上下文，超预算截断并标注。 */
    private String expandBlock(String blockKey, Chunk hit, int budget, String query) {
        List<Chunk> group = blocks.getOrDefault(blockKey, List.of(hit));
        int start = group.indexOf(hit);
        var ordered = new ArrayList<Chunk>();
        if (start >= 0) {
            // 命中块必须排在首位，避免大父块按原文顺序拼接时把命中内容挤出预算。
            ordered.addAll(group.subList(start, group.size()));
            ordered.addAll(group.subList(0, start));
        } else {
            ordered.add(hit);
        }
        var sb = new StringBuilder();
        for (Chunk c : ordered) {
            if (sb.length() > 0) sb.append('\n');
            sb.append(c.content());
            if (sb.length() >= Math.min(BLOCK_CAP, budget)) break;
        }
        String text = sb.toString();
        int cap = Math.min(BLOCK_CAP, Math.max(120, budget));
        if (text.length() > cap) return windowAround(text, cap, query);
        return text.trim();
    }

    /** 截断时优先保住查询命中的片段，避免 300 字窗口把关键命令切掉。 */
    private static String windowAround(String text, int cap, String query) {
        int anchor = query == null || query.isBlank() ? -1 : text.indexOf(query.trim());
        if (anchor < 0 && query != null) {
            for (String token : query.trim().split("\\s+")) {
                if (token.length() < 4) continue;
                int found = text.indexOf(token);
                if (found >= 0) { anchor = found; break; }
            }
        }
        if (anchor < 0) return text.substring(0, cap) + " …";
        int queryLen = query == null ? 0 : query.trim().length();
        if (anchor + queryLen <= cap) return text.substring(0, cap) + " …";
        int from = Math.max(0, Math.min(anchor - 40, text.length() - cap + 2));
        return "… " + text.substring(from, Math.min(text.length(), from + cap - 2));
    }

    private Evidence toEvidence(Chunk rep, String expanded, double score) {
        return new Evidence(rep.id(), expanded, rep.source(), rep.type(), rep.reviewStatus(), score);
    }

    /** 关卡首个设备作为默认焦点设备；无设备则返回空（level 通用检索）。 */
    public String defaultFocusDevice(String levelId) {
        if (levelId == null) return "";
        try {
            var devices = catalog.level(levelId).devices();
            return devices.isEmpty() ? "" : devices.getFirst().id();
        } catch (RuntimeException ex) { return ""; }
    }
}
