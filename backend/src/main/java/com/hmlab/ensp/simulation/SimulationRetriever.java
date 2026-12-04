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
 * AI 仿真终端的知识库检索器：BM25 + 向量 + small-to-big 三路召回，加权 RRF 融合后再做在线精排。
 * 语料复用 KnowledgeCatalog 已产出的 chunks，加载期派生 BM25 语料与父块索引。
 * 向量服务不可用时自动退化为 BM25；Reranker 未配置或失败时自动保持 RRF 排序。
 */
@Component
public class SimulationRetriever {
    /** RAG 检索分阶段耗时埋点日志，与终端命令链路共用同一 logger 便于对照。 */
    private static final Logger perf = LoggerFactory.getLogger("com.hmlab.ensp.perf");
    public record Evidence(String id, String content, String source, String type, String reviewStatus, double score) {}

    // —— 可调参数：默认值集中常量，Spring 装配时由 gateway.retrieval.* 配置覆盖 ——
    private static final double K1 = 1.5, B = 0.75;
    private static final int RRF_K = 60;                    // RRF 平滑常数，工业标准默认 60
    private static final double BM25_WEIGHT = 1.0;          // BM25 路 RRF 权重
    private static final double VECTOR_WEIGHT = 0.7;        // 向量路 RRF 权重
    private static final double SMALL_TO_BIG_WEIGHT = 0.3;  // 父块聚合路 RRF 权重
    private static final double TOP_RANK_BONUS = 0.5;       // 首名加成，降低单路抖动导致的翻转
    private static final double RERANK_WEIGHT = 0.7;        // 位置感知融合中精排分数占比
    private static final double POSITION_DECAY = 0.95;      // RRF 名次位置衰减系数
    private static final int RERANK_TOP_N = 20;              // 送入 reranker 的候选数
    private static final int CANDIDATE_LIMIT = 100;          // 单路入融合上限（语料已达千级，100 足够覆盖相关块）
    private static final double VECTOR_MIN_SCORE = 0.70;     // 真实 embedding 余弦阈值，低于此值不进融合
    private static final double BM25_MIN_RATIO = 0.20;       // BM25 相对榜首的保留比例，0 表示不截断
    private static final int MIN_CHUNK_CHARS = 40;   // 低于此长度的块不进检索索引
    private static final int DEFAULT_TOP_K = 3;         // 最多注入证据块数
    private static final int DEFAULT_CHAR_BUDGET = 700; // 所有证据合并字符预算
    private static final int BLOCK_CAP = 300;           // 单块扩块后最大字符

    private final boolean vectorEnabled;
    private final int topK;
    private final int charBudget;
    private final Reranker reranker;
    private final double bm25Weight;
    private final double vectorWeight;
    private final double smallToBigWeight;
    private final double topRankBonus;
    private final double rerankWeight;
    private final double positionDecay;
    private final int rerankTopN;
    private final int candidateLimit;
    private final double vectorMinScore;
    private final double bm25MinRatio;
    private final int rrfK;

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
    private record Scored(Chunk chunk, double score) {}
    private record RankedIndex(Indexed indexed, double score) {}
    /** 向量路结果：分别记录 embedding 与本地向量检索耗时，便于定位慢在远程调用还是本地扫描。 */
    private record VectorResult(List<LocalVectorStore.Hit> hits, long embedNanos, long searchNanos) {
        static VectorResult empty() { return new VectorResult(List.of(), 0L, 0L); }
    }
    private record Tuning(double bm25Weight, double vectorWeight, double smallToBigWeight, double topRankBonus,
                          double rerankWeight, double positionDecay, int rerankTopN, int candidateLimit,
                          double vectorMinScore, double bm25MinRatio, int rrfK) {}

    /** 测试与直连用法：保持默认配置（向量路开启、top-k=3、预算 700）。 */
    public SimulationRetriever(KnowledgeCatalog catalog) {
        this(catalog, null, null, true, DEFAULT_TOP_K, DEFAULT_CHAR_BUDGET);
    }

    public SimulationRetriever(KnowledgeCatalog catalog, boolean vectorEnabled, int topK, int charBudget) {
        this(catalog, null, null, vectorEnabled, topK, charBudget);
    }

    @Autowired
    public SimulationRetriever(KnowledgeCatalog catalog, EmbeddingClient embeddingClient, Reranker reranker,
            @Value("${gateway.retrieval.vector-enabled:true}") boolean vectorEnabled,
            @Value("${gateway.retrieval.top-k:3}") int topK,
            @Value("${gateway.retrieval.char-budget:700}") int charBudget,
            @Value("${gateway.retrieval.bm25-weight:1.0}") double bm25Weight,
            @Value("${gateway.retrieval.vector-weight:0.7}") double vectorWeight,
            @Value("${gateway.retrieval.small-to-big-weight:0.3}") double smallToBigWeight,
            @Value("${gateway.retrieval.top-rank-bonus:0.5}") double topRankBonus,
            @Value("${gateway.retrieval.rerank-weight:0.7}") double rerankWeight,
            @Value("${gateway.retrieval.position-decay:0.95}") double positionDecay,
            @Value("${gateway.retrieval.rerank-top-n:20}") int rerankTopN,
            @Value("${gateway.retrieval.candidate-limit:100}") int candidateLimit,
            @Value("${gateway.retrieval.vector-min-score:0.70}") double vectorMinScore,
            @Value("${gateway.retrieval.bm25-min-ratio:0.20}") double bm25MinRatio,
            @Value("${gateway.retrieval.rrf-k:60}") int rrfK) {
        this(catalog, embeddingClient, reranker, vectorEnabled, topK, charBudget,
            new Tuning(bm25Weight, vectorWeight, smallToBigWeight, topRankBonus, rerankWeight, positionDecay,
                rerankTopN, candidateLimit, vectorMinScore, bm25MinRatio, rrfK));
    }

    /** 测试可注入桩 Reranker，并直接指定融合参数。 */
    public SimulationRetriever(KnowledgeCatalog catalog, EmbeddingClient embeddingClient, Reranker reranker,
                               boolean vectorEnabled, int topK, int charBudget) {
        this(catalog, embeddingClient, reranker, vectorEnabled, topK, charBudget,
            new Tuning(BM25_WEIGHT, VECTOR_WEIGHT, SMALL_TO_BIG_WEIGHT, TOP_RANK_BONUS, RERANK_WEIGHT,
                POSITION_DECAY, RERANK_TOP_N, CANDIDATE_LIMIT, VECTOR_MIN_SCORE, BM25_MIN_RATIO, RRF_K));
    }

    private SimulationRetriever(KnowledgeCatalog catalog, EmbeddingClient embeddingClient, Reranker reranker,
                                boolean vectorEnabled, int topK, int charBudget, Tuning tuning) {
        this.catalog = catalog;
        this.embeddingClient = embeddingClient;
        this.reranker = reranker;
        this.vectorEnabled = vectorEnabled;
        this.topK = Math.max(1, topK);
        this.charBudget = Math.max(120, charBudget);
        this.bm25Weight = Math.max(0.0, tuning.bm25Weight());
        this.vectorWeight = Math.max(0.0, tuning.vectorWeight());
        this.smallToBigWeight = Math.max(0.0, tuning.smallToBigWeight());
        this.topRankBonus = Math.max(0.0, tuning.topRankBonus());
        this.rerankWeight = Math.max(0.0, Math.min(1.0, tuning.rerankWeight()));
        this.positionDecay = Math.max(0.0, Math.min(1.0, tuning.positionDecay()));
        this.rerankTopN = Math.max(1, tuning.rerankTopN());
        this.candidateLimit = Math.max(1, tuning.candidateLimit());
        this.vectorMinScore = Math.max(-1.0, Math.min(1.0, tuning.vectorMinScore()));
        this.bm25MinRatio = Math.max(0.0, Math.min(1.0, tuning.bm25MinRatio()));
        this.rrfK = Math.max(1, tuning.rrfK());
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

        // Stage A：全文检索，不按关卡/设备做任何预过滤。
        List<Indexed> cands = index;
        long tScope = System.nanoTime();

        // Stage B：BM25、向量、small-to-big 三路召回；向量不可用时自动退化为 BM25。
        var lexical = rank(cands, queryTerms);
        long tBm25 = System.nanoTime();
        boolean question = QUESTION.matcher(command).find();
        VectorResult vectorResult = VectorResult.empty();
        if (vectorEnabled) {
            var allowedIds = cands.stream().map(d -> d.chunk().id()).collect(java.util.stream.Collectors.toSet());
            vectorResult = vectorHits(q, allowedIds);
        }
        List<LocalVectorStore.Hit> vectorHits = vectorResult.hits();
        List<String> lexicalIds = lexical.stream().map(d -> d.chunk().id()).toList();
        List<String> vectorIds = vectorHits.stream().map(LocalVectorStore.Hit::id).toList();
        long tVector = System.nanoTime();
        List<String> blockIds = smallToBigIds(lexical, vectorHits);
        long tBlock = System.nanoTime();
        var rrfRanked = RrfFusion.fuse(List.of(
            new RrfFusion.Route(lexicalIds, bm25Weight),
            new RrfFusion.Route(vectorIds, vectorWeight),
            new RrfFusion.Route(blockIds, smallToBigWeight)), rrfK, topRankBonus);
        long tRrf = System.nanoTime();
        // Stage C：在线精排 + 位置感知融合；未配置或失败时保持 RRF 排序。
        var ranked = rerank(q, rrfRanked);
        long tRerank = System.nanoTime();
        int rerankedCount = reranker != null && reranker.configured() ? Math.min(rrfRanked.size(), rerankTopN) : 0;
        var scoredList = new ArrayList<Scored>();
        for (var r : ranked) {
            Chunk chunk = byId.get(r.id());
            if (chunk != null) scoredList.add(new Scored(chunk, r.score()));
        }
        var scored = List.copyOf(scoredList);
        String route = "BM25" + (vectorIds.isEmpty() ? "" : "+向量") + (blockIds.isEmpty() ? "" : "+small-to-big")
            + (question ? "(提问)" : "(命令)") + (vectorEnabled && vectorIds.isEmpty() ? "(向量无命中)" : "");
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
            perf.info("[RAG证据] #{} chunkId={} 融合分={} 类型={} 审核={} 设备={} 来源={} 扩块后={}字 正文预览=\"{}\"",
                out.size() + 1, c.id(), String.format("%.4f", s.score()), c.type(), c.reviewStatus(),
                c.deviceId() == null || c.deviceId().isEmpty() ? "(关卡级)" : c.deviceId(), c.source(), expanded.length(), preview(c.content()));
            budget -= expanded.length();
            if (budget <= 0 && out.size() >= 1) { out.add(toEvidence(s.chunk(), expanded, s.score())); break; }
            out.add(toEvidence(s.chunk(), expanded, s.score()));
        }
        long tEnd = System.nanoTime();
        perf.info("[RAG结束] 证据={} 总耗时={}ms", out.size(), ms(tEnd - t0));
        // 三类口径分开打印：候选（打分）/ 各路入融合 / 最终注入，避免把中间列表误读成召回量。
        perf.info("[耗时] RAG检索 level={} view={} cmd=\"{}\" 路由={} | 作用域={}ms(候选{}块) | BM25={}ms(入融合{}条) 向量={}ms(入融合{}条: embedding={}ms + 检索={}ms) 父块={}ms(入融合{}条) | RRF={}ms(融合{}条) | 精排={}ms(送入{}条) | 扩块={}ms(注入{}条) | 总耗时={}ms",
            levelId, view, abbrev(q), route,
            (tScope - t0) / 1_000_000, cands.size(),
            (tBm25 - tScope) / 1_000_000, lexicalIds.size(),
            (tVector - tBm25) / 1_000_000, vectorIds.size(),
            vectorResult.embedNanos() / 1_000_000, vectorResult.searchNanos() / 1_000_000,
            (tBlock - tVector) / 1_000_000, blockIds.size(),
            (tRrf - tBlock) / 1_000_000, rrfRanked.size(),
            (tRerank - tRrf) / 1_000_000, rerankedCount,
            (tEnd - tScore) / 1_000_000, out.size(),
            (tEnd - t0) / 1_000_000);
        return out;
    }

    /** 向量路：v1 本地哈希直接算；v2 调用远程 embedding 后查库，失败静默降级。 */
    private VectorResult vectorHits(String query, Set<String> allowedIds) {
        LocalVectorStore store = catalog.vectorStore();
        if (!store.available() || allowedIds.isEmpty()) return VectorResult.empty();
        if (store.localHash()) {
            long tSearch = System.nanoTime();
            var hits = store.search(query, allowedIds, candidateLimit);
            return new VectorResult(hits, 0L, System.nanoTime() - tSearch);
        }
        if (embeddingClient == null || !embeddingClient.configured()) return VectorResult.empty();
        long tEmbed = System.nanoTime();
        double[] vector = embeddingClient.embed(query).orElse(null);
        long embedNanos = System.nanoTime() - tEmbed;
        if (vector == null || vector.length != store.dimension()) {
            return new VectorResult(List.of(), embedNanos, 0L);
        }
        long tSearch = System.nanoTime();
        // 相似度阈值 + top-N 双重限制：余弦几乎恒正，0.0 等于不过滤，会把全量语料带进融合。
        var hits = store.search(vector, allowedIds, candidateLimit, vectorMinScore);
        return new VectorResult(hits, embedNanos, System.nanoTime() - tSearch);
    }

    private static long ms(long nanos) { return nanos / 1_000_000; }

    private static String abbrev(String s) { return SimulationCommandLog.command(s); }

    /** 日志预览：折叠空白并截断，单条证据正文最多展示 80 字。 */
    private static String preview(String text) {
        String flat = text == null ? "" : text.replaceAll("\\s+", " ").trim();
        return flat.length() <= 80 ? flat : flat.substring(0, 80) + "…";
    }

    /** BM25 单路：全量算分一次（旧实现比较器里重复算分），再按相对分与 top-N 双重截断。 */
    private List<Indexed> rank(List<Indexed> candidates, Set<String> queryTerms) {
        var scored = new ArrayList<RankedIndex>(candidates.size());
        for (Indexed candidate : candidates) {
            double score = bm25(candidate, queryTerms);
            if (score > 0) scored.add(new RankedIndex(candidate, score));
        }
        if (scored.isEmpty()) return List.of();
        scored.sort((a, b) -> {
            int byScore = Double.compare(b.score(), a.score());
            return byScore != 0 ? byScore : a.indexed().chunk().id().compareTo(b.indexed().chunk().id());
        });
        // BM25 分值量纲随查询变化，用“相对榜首的比例”截断比绝对阈值稳定；0 表示不截断。
        double floor = scored.get(0).score() * bm25MinRatio;
        var ranked = new ArrayList<Indexed>();
        for (RankedIndex entry : scored) {
            if (ranked.size() >= candidateLimit || entry.score() < floor) break;
            ranked.add(entry.indexed());
        }
        return ranked;
    }
    /** 第三路 small-to-big：按父块聚合 BM25/向量名次，返回每个父块最具代表性的命中块。 */
    private List<String> smallToBigIds(List<Indexed> lexical, List<LocalVectorStore.Hit> vectorHits) {
        Map<String, Double> blockScores = new LinkedHashMap<>();
        Map<String, Double> bestScore = new HashMap<>();
        Map<String, String> bestChunk = new HashMap<>();
        for (int i = 0; i < lexical.size() && i < candidateLimit; i++) {
            Chunk chunk = lexical.get(i).chunk();
            contribute(blockScores, bestScore, bestChunk, chunk, bm25Weight / (rrfK + i + 1.0));
        }
        for (int i = 0; i < vectorHits.size() && i < candidateLimit; i++) {
            Chunk chunk = byId.get(vectorHits.get(i).id());
            if (chunk != null) {
                contribute(blockScores, bestScore, bestChunk, chunk, vectorWeight / (rrfK + i + 1.0));
            }
        }
        return blockScores.entrySet().stream()
            .sorted((a, b) -> {
                int byScore = Double.compare(b.getValue(), a.getValue());
                return byScore != 0 ? byScore : a.getKey().compareTo(b.getKey());
            })
            .limit(candidateLimit)
            .map(entry -> bestChunk.get(entry.getKey()))
            .filter(Objects::nonNull)
            .toList();
    }

    private void contribute(Map<String, Double> blockScores, Map<String, Double> bestScore,
                            Map<String, String> bestChunk, Chunk chunk, double contribution) {
        String blockKey = blockKeyOf(chunk);
        blockScores.merge(blockKey, contribution, Double::sum);
        if (contribution > bestScore.getOrDefault(blockKey, -1.0)) {
            bestScore.put(blockKey, contribution);
            bestChunk.put(blockKey, chunk.id());
        }
    }

    /** 在线精排：仅对 RRF 顶部候选打分，再做位置感知融合；失败返回原排序。 */
    private List<RrfFusion.Ranked> rerank(String query, List<RrfFusion.Ranked> rrfRanked) {
        if (reranker == null || !reranker.configured() || rrfRanked.size() <= 1) return rrfRanked;
        int size = Math.min(rrfRanked.size(), rerankTopN);
        List<String> documents = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            Chunk chunk = byId.get(rrfRanked.get(i).id());
            documents.add(chunk == null ? "" : chunk.content());
        }
        List<Reranker.Hit> hits = reranker.rerank(query, documents, size);
        if (hits.isEmpty()) return rrfRanked;
        Map<String, Double> scores = new HashMap<>();
        for (Reranker.Hit hit : hits) {
            if (hit.index() >= 0 && hit.index() < size) {
                scores.put(rrfRanked.get(hit.index()).id(), hit.score());
            }
        }
        if (scores.isEmpty()) return rrfRanked;
        List<RrfFusion.Ranked> blended = new ArrayList<>(rrfRanked.size());
        for (PositionAwareBlend.Result result : PositionAwareBlend.blend(rrfRanked, scores, rerankWeight, positionDecay)) {
            blended.add(new RrfFusion.Ranked(result.id(), result.score()));
        }
        return blended;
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
