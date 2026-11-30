package com.hmlab.ensp.simulation;

import com.hmlab.ensp.workbench.KnowledgeCatalog;
import com.hmlab.ensp.workbench.KnowledgeCatalog.Chunk;
import com.hmlab.ensp.workbench.KnowledgeCatalog.Step;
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
 * AI 仿真终端的知识库检索器：关卡绑定 + 四路召回 + RRF 融合。
 * 语料复用 KnowledgeCatalog 已产出的 chunks/steps，加载期派生三索引：
 * 命令倒排（step→chunk）、chunk BM25 语料、(levelId,正文块)→有序 chunk 块图。
 * 检索阶段：作用域硬过滤 → exact/BM25/entity/vector 四路召回 → RRF → 块去重与 small-to-big 扩块。
 */
@Component
public class SimulationRetriever {
    /** RAG 检索分阶段耗时埋点日志，与终端命令链路共用同一 logger 便于对照。 */
    private static final Logger perf = LoggerFactory.getLogger("com.hmlab.ensp.perf");
    public record Evidence(String id, String content, String source, String type, String reviewStatus, double score) {}

    // —— 可调参数：默认值集中常量，Spring 装配时由 gateway.retrieval.* 配置覆盖 ——
    private static final double K1 = 1.5, B = 0.75;
    private static final int RRF_K = 60;
    private static final int DEFAULT_TOP_K = 4;         // 最多注入证据块数
    private static final int DEFAULT_CHAR_BUDGET = 1500; // 所有证据合并字符预算
    private static final int BLOCK_CAP = 600;           // 单块扩块后最大字符

    private final boolean vectorEnabled;
    private final int topK;
    private final int charBudget;

    private static final Pattern BLOCK = Pattern.compile("正文块\\s*(\\d+)");
    private static final Pattern IP = Pattern.compile("\\b\\d{1,3}(?:\\.\\d{1,3}){3}\\b");
    private static final Pattern IFACE = Pattern.compile("\\b(?:GigabitEthernet|Ethernet|Eth-Trunk|LoopBack|Vlanif|GE)\\s*\\d+(?:/\\d+){0,2}", Pattern.CASE_INSENSITIVE);
    private static final Pattern VLAN = Pattern.compile("\\b(?:vlan|VLAN)\\s*(\\d{1,4})\\b");
    private static final Pattern WHY = Pattern.compile("为什么|作用|含义|什么是|区别|原因");
    private static final Pattern TOKEN = Pattern.compile("[a-z0-9]+(?:[./-][a-z0-9]+)*|[\\p{IsHan}]{1,2}");

    private final KnowledgeCatalog catalog;
    private final List<Indexed> index = new ArrayList<>();
    private final Map<String, Chunk> byId = new HashMap<>();
    private final Map<String, Integer> docFreq = new HashMap<>();
    private final Map<String, List<Chunk>> blocks = new LinkedHashMap<>();
    private final Map<String, List<Step>> stepsByLevel = new HashMap<>();
    private final Map<String, Set<String>> commandsByChunk = new HashMap<>();
    private final Map<String, Set<String>> viewsByChunk = new HashMap<>();
    private final double avgLen;

    private record Indexed(Chunk chunk, Map<String, Integer> termCount, int len, String blockKey) {}

    /** 测试与直连用法：保持默认配置（向量路开启、top-k=4、预算 1500）。 */
    public SimulationRetriever(KnowledgeCatalog catalog) {
        this(catalog, true, DEFAULT_TOP_K, DEFAULT_CHAR_BUDGET);
    }

    @Autowired
    public SimulationRetriever(KnowledgeCatalog catalog,
            @Value("${gateway.retrieval.vector-enabled:true}") boolean vectorEnabled,
            @Value("${gateway.retrieval.top-k:4}") int topK,
            @Value("${gateway.retrieval.char-budget:1500}") int charBudget) {
        this.catalog = catalog;
        this.vectorEnabled = vectorEnabled;
        this.topK = Math.max(1, topK);
        this.charBudget = Math.max(120, charBudget);
        // 命令倒排：step.command → step.chunkId
        for (Step s : catalog.steps()) {
            stepsByLevel.computeIfAbsent(s.levelId(), k -> new ArrayList<>()).add(s);
            if (s.chunkId() != null && !s.chunkId().isBlank()) {
                commandsByChunk.computeIfAbsent(s.chunkId(), k -> new HashSet<>()).add(s.command());
                if (s.requiredView() != null) viewsByChunk.computeIfAbsent(s.chunkId(), k -> new HashSet<>()).add(s.requiredView());
            }
        }
        // BM25 语料 + 块图
        int idCounter = 0;
        long totalLen = 0;
        for (Chunk c : catalog.chunks()) {
            byId.put(c.id(), c);
            String blockKey = blockKey(c, idCounter++);
            blocks.computeIfAbsent(blockKey, k -> new ArrayList<>()).add(c);
            Map<String, Integer> tc = new HashMap<>();
            for (String t : tokenize(c.content() + " " + String.join(" ", c.commands()) + " " + String.join(" ", c.entities())))
                tc.merge(t, 1, Integer::sum);
            int len = Math.max(1, tc.values().stream().mapToInt(Integer::intValue).sum());
            index.add(new Indexed(c, tc, len, blockKey));
            totalLen += len;
            for (String t : tc.keySet()) docFreq.merge(t, 1, Integer::sum);
        }
        this.avgLen = index.isEmpty() ? 1 : (double) totalLen / index.size();
    }

    private String blockKey(Chunk c, int seq) {
        Matcher m = c.source() == null ? null : BLOCK.matcher(c.source());
        if (m != null && m.find()) return c.levelId() + ":b" + m.group(1);
        return c.levelId() + ":s" + seq + ":" + c.id();
    }

    private static List<String> tokenize(String value) {
        var out = new ArrayList<String>();
        if (value == null) return out;
        Matcher m = TOKEN.matcher(value.toLowerCase(Locale.ROOT));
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

        // Stage A：共享硬过滤。关卡永远不能跨域；冲突资料也不能作为回退证据。
        List<Indexed> cands = scope(index, levelId, focusDevice);
        long tScope = System.nanoTime();

        // Stage B：四路独立排名，之后统一 RRF。向量路失败/为空时只禁用该路。
        var exact = rank(cands, d -> cmdScore(q, commandsFor(d.chunk())));
        var lexical = rank(cands, d -> bm25(d, queryTerms));
        var entity = rank(cands, d -> overlap(entitiesOf(q), entitiesOf(d.chunk().content() + " " + String.join(" ", d.chunk().entities()))));
        var allowedIds = cands.stream().map(d -> d.chunk().id()).collect(java.util.stream.Collectors.toSet());
        // 向量路可整体关闭或不可用：降级只丢该路，精确/BM25/实体三路照常工作，不阻断命令。
        List<LocalVectorStore.Hit> vectorHits = vectorEnabled && catalog.vectorStore().available()
                ? catalog.vectorStore().search(q, allowedIds, cands.size()) : List.of();
        var fused = new HashMap<String, Double>();
        addRrf(fused, exact); addRrf(fused, lexical); addRrf(fused, entity);
        for (int i = 0; i < vectorHits.size(); i++) fused.merge(vectorHits.get(i).id(), 1.0 / (RRF_K + i + 1), Double::sum);
        record Scored(Chunk chunk, double score) {}
        var scored = fused.entrySet().stream().map(e -> new Scored(byId.get(e.getKey()), e.getValue()))
                .filter(e -> e.chunk() != null).sorted(Comparator.comparingDouble(Scored::score).reversed()
                        .thenComparing(e -> e.chunk().id())).toList();
        long tScore = System.nanoTime();
        long tRank = System.nanoTime();

        // Stage D：按块去重，top-k 与字符预算，仅对胜者做 small-to-big 扩块
        var used = new HashSet<String>();
        var out = new ArrayList<Evidence>();
        int budget = charBudget;
        for (var s : scored) {
            if (out.size() >= topK) break;
            String bk = blockKeyOf(s.chunk());
            if (!used.add(bk)) continue;
            String expanded = expandBlock(bk, s.chunk(), budget);
            if (expanded.isBlank()) continue;
            // 逐条打印最终入选证据的 chunk 明细，便于在 IDE 终端回看召回质量。
            var c = s.chunk();
            perf.info("[RAG证据] #{} chunkId={} RRF分={} 类型={} 审核={} 设备={} 来源={} 扩块后={}字 正文预览=\"{}\"",
                out.size() + 1, c.id(), String.format("%.4f", s.score()), c.type(), c.reviewStatus(),
                c.deviceId().isEmpty() ? "(关卡级)" : c.deviceId(), c.source(), expanded.length(), preview(c.content()));
            budget -= expanded.length();
            if (budget <= 0 && out.size() >= 1) { out.add(toEvidence(s.chunk(), expanded, s.score())); break; }
            out.add(toEvidence(s.chunk(), expanded, s.score()));
        }
        long tEnd = System.nanoTime();
        perf.info("[RAG结束] 证据={} 总耗时={}ms", out.size(), ms(tEnd - t0));
        perf.info("[耗时] RAG检索 level={} view={} cmd=\"{}\" 作用域过滤={}ms(候选{}) 四路召回/RRF={}ms 排序={}ms(融合{}) 扩块={}ms(命中{}) 总耗时={}ms",
            levelId, view, abbrev(q), (tScope - t0) / 1_000_000, cands.size(), (tScore - tScope) / 1_000_000,
            (tRank - tScore) / 1_000_000, scored.size(), (tEnd - tRank) / 1_000_000, out.size(), (tEnd - t0) / 1_000_000);
        return out;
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
            if (!c.deviceId().isEmpty() && focusDevice != null && !focusDevice.isEmpty() && !c.deviceId().equalsIgnoreCase(focusDevice)) continue;
            if ("conflict".equals(c.reviewStatus())) continue;
            res.add(d);
        }
        return res;
    }

    private interface ScoreFunction { double score(Indexed indexed); }
    private List<Indexed> rank(List<Indexed> candidates, ScoreFunction scorer) {
        return candidates.stream().filter(d -> scorer.score(d) > 0)
                .sorted(Comparator.comparingDouble(scorer::score).reversed().thenComparing(d -> d.chunk().id())).toList();
    }
    private void addRrf(Map<String, Double> fused, List<Indexed> ranked) {
        for (int i = 0; i < ranked.size(); i++) fused.merge(ranked.get(i).chunk().id(), 1.0 / (RRF_K + i + 1), Double::sum);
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

    private Set<String> commandsFor(Chunk c) {
        var set = new HashSet<>(c.commands());
        set.addAll(commandsByChunk.getOrDefault(c.id(), Set.of()));
        return set;
    }

    /** 命令匹配：精确 1.0 / 唯一缩写或前缀 0.6 / 命令头相同参数不同 0.3。 */
    private double cmdScore(String query, Set<String> commands) {
        String ql = query.toLowerCase().trim();
        String[] qt = ql.split("\\s+");
        double best = 0;
        for (String c : commands) {
            if (c == null) continue;
            String cl = c.toLowerCase().trim();
            if (cl.equals(ql)) { best = Math.max(best, 1.0); continue; }
            String[] ct = cl.split("\\s+");
            if (ct.length == 0 || qt.length == 0) continue;
            if (cl.startsWith(ql) || abbrevMatches(qt, ct)) best = Math.max(best, 0.6);
            else if (ct[0].equals(qt[0])) best = Math.max(best, 0.3);
        }
        return best;
    }

    /** VRP 唯一缩写：查询每个词都是命令对应词的前缀，且词数一致或为命令前缀序列。 */
    private boolean abbrevMatches(String[] qt, String[] ct) {
        if (qt.length > ct.length) return false;
        for (int i = 0; i < qt.length; i++) if (!ct[i].startsWith(qt[i])) return false;
        return true;
    }

    private double typeIntent(String type, String q, boolean hasCmdHit) {
        boolean why = WHY.matcher(q).find();
        if (why) return "concept".equals(type) ? 1.0 : 0.0;
        if (hasCmdHit) return ("configuration".equals(type) || "output_sample".equals(type)) ? 1.0 : 0.0;
        return 0.0;
    }

    private double scopePrior(String chunkDevice, String focusDevice, Set<String> views, String view) {
        double base = chunkDevice.isEmpty() ? 0.5 : (focusDevice != null && !focusDevice.isEmpty() && chunkDevice.equalsIgnoreCase(focusDevice)) ? 1.0 : 0.3;
        if (view != null && views.contains(view)) base = Math.min(1.0, base + 0.2);
        return base;
    }

    private double reviewPrior(String status) {
        return switch (status == null ? "" : status) {
            case "verified" -> 1.0;
            case "unreviewed" -> 0.6;
            case "conflict" -> 0.0;
            default -> 0.4;
        };
    }

    private Set<String> entitiesOf(String text) {
        var s = new HashSet<String>();
        if (text == null) return s;
        Matcher m = IP.matcher(text); while (m.find()) s.add("ip:" + m.group());
        Matcher i = IFACE.matcher(text); while (i.find()) s.add("if:" + i.group().replaceAll("\\s+", "").toLowerCase(Locale.ROOT));
        Matcher v = VLAN.matcher(text); while (v.find()) s.add("vlan:" + Integer.parseInt(v.group(1)));
        return s;
    }

    private double overlap(Set<String> a, Set<String> b) {
        if (a.isEmpty()) return 0;
        int hit = 0; for (String t : a) if (b.contains(t)) hit++;
        return (double) hit / a.size();
    }

    private String blockKeyOf(Chunk c) {
        Matcher m = c.source() == null ? null : BLOCK.matcher(c.source());
        if (m != null && m.find()) return c.levelId() + ":b" + m.group(1);
        return c.levelId() + ":s:" + c.id();
    }

    /** small-to-big：把命中块所在"正文块"的相邻 chunk 合并成连贯上下文，超预算截断并标注。 */
    private String expandBlock(String blockKey, Chunk hit, int budget) {
        List<Chunk> group = blocks.getOrDefault(blockKey, List.of(hit));
        var sb = new StringBuilder();
        for (Chunk c : group) {
            if (sb.length() > 0) sb.append('\n');
            sb.append(c.content());
            if (sb.length() >= Math.min(BLOCK_CAP, budget)) break;
        }
        String text = sb.toString();
        int cap = Math.min(BLOCK_CAP, Math.max(120, budget));
        if (text.length() > cap) text = text.substring(0, cap) + " …";
        return text.trim();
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
