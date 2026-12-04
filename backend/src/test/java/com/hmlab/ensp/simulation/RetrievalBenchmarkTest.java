package com.hmlab.ensp.simulation;

import com.hmlab.ensp.workbench.KnowledgeCatalog;
import com.hmlab.ensp.workbench.LocalVectorStore;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 检索链路基准：向量检索延迟、RRF 融合耗时、Hybrid RRF 与 BM25-only 的 NDCG 对比。
 *
 * <p>全部使用确定性合成数据，不依赖外部 embedding/reranker 服务，可在 CI 中重复运行。</p>
 */
class RetrievalBenchmarkTest {

    private static final int DIMENSION = 1024;
    private static final int VECTOR_COUNT = 1000;

    @Test
    void benchmarkVectorSearchRrfFusionAndNdcg() {
        double vectorAvgMs = benchmarkVectorSearch();
        double rrfAvgMs = benchmarkRrfFusion();
        double[] ndcg = benchmarkNdcg();

        System.out.printf("[基准] 向量检索 %d×%d Top10 平均 %.3f ms%n", VECTOR_COUNT, DIMENSION, vectorAvgMs);
        System.out.printf("[基准] 三路×90（270 候选）RRF 融合平均 %.4f ms%n", rrfAvgMs);
        System.out.printf("[基准] NDCG@10 BM25-only=%.4f Hybrid-RRF=%.4f 提升=%.1f%%%n",
            ndcg[0], ndcg[1], ndcg[2] * 100);
        System.out.printf("[基准] NDCG@10 Hybrid+PositionAwareRerank=%.4f%n", ndcg[3]);

        assertTrue(vectorAvgMs < 50, "千级 1024 维向量检索应在毫秒级完成");
        assertTrue(rrfAvgMs < 5, "RRF 融合应为亚毫秒级");
        assertTrue(ndcg[1] > ndcg[0], "Hybrid RRF 的 NDCG 应优于 BM25-only");
        assertTrue(ndcg[3] >= ndcg[1], "位置感知精排不应降低 NDCG");
    }

    /** 千级 1024 维向量、Top10 暴力余弦检索。 */
    private double benchmarkVectorSearch() {
        Random random = new Random(42);
        List<KnowledgeCatalog.VectorRecord> records = new ArrayList<>(VECTOR_COUNT);
        for (int i = 0; i < VECTOR_COUNT; i++) {
            List<Double> values = new ArrayList<>(DIMENSION);
            for (double value : unitVector(random)) values.add(value);
            records.add(new KnowledgeCatalog.VectorRecord("v" + i, values, "hash" + i,
                "text-embedding-v4", "text-embedding-v4"));
        }
        LocalVectorStore store = new LocalVectorStore(records, DIMENSION, "text-embedding-v4");
        Set<String> allowed = new HashSet<>();
        for (int i = 0; i < VECTOR_COUNT; i++) allowed.add("v" + i);
        double[] query = unitVector(random);

        for (int i = 0; i < 200; i++) store.search(query, allowed, 10, -1.0);
        long begin = System.nanoTime();
        int rounds = 500;
        for (int i = 0; i < rounds; i++) {
            assertEquals(10, store.search(query, allowed, 10, -1.0).size());
        }
        return (System.nanoTime() - begin) / 1_000_000.0 / rounds;
    }

    /** 三路各 90 候选（共 270）的加权 RRF 融合。 */
    private double benchmarkRrfFusion() {
        List<RrfFusion.Route> routes = new ArrayList<>();
        for (int route = 0; route < 3; route++) {
            List<String> ids = new ArrayList<>(90);
            for (int i = 0; i < 90; i++) ids.add("d" + ((i * 7 + route) % 400));
            routes.add(new RrfFusion.Route(ids, 1.0 - route * 0.3));
        }
        for (int i = 0; i < 50; i++) RrfFusion.fuse(routes, 60, 0.5);
        long begin = System.nanoTime();
        int rounds = 500;
        for (int i = 0; i < rounds; i++) {
            assertTrue(RrfFusion.fuse(routes, 60, 0.5).size() > 0);
        }
        return (System.nanoTime() - begin) / 1_000_000.0 / rounds;
    }

    /** 合成 30 个查询：BM25 只命中少量相关块，向量/父块路补齐其余相关块。 */
    private double[] benchmarkNdcg() {
        int queries = 30;
        double bm25Ndcg = 0;
        double hybridNdcg = 0;
        double rerankNdcg = 0;
        for (int q = 0; q < queries; q++) {
            List<String> relevant = new ArrayList<>();
            for (int i = 0; i < 10; i++) relevant.add("d" + ((q * 10 + i) % 200));
            Set<String> relevantSet = new HashSet<>(relevant);
            List<String> lexical = route(30, noiseIds(relevantSet, 200, q * 3));
            lexical.set(0, relevant.get(0));
            lexical.set(6, relevant.get(1));
            for (int i = 2; i < 10; i++) lexical.set(14 + i, relevant.get(i));

            List<String> vector = route(30, noiseIds(relevantSet, 200, q * 3 + 1));
            vector.set(0, relevant.get(2));
            vector.set(1, relevant.get(3));
            vector.set(2, relevant.get(4));
            vector.set(20, relevant.get(1));

            List<String> block = route(30, noiseIds(relevantSet, 200, q * 3 + 2));
            block.set(0, relevant.get(5));
            block.set(1, relevant.get(6));
            block.set(15, relevant.get(0));
            block.set(16, relevant.get(2));

            bm25Ndcg += ndcg(lexical.subList(0, 10), relevantSet, 10);
            var fused = RrfFusion.fuse(List.of(
                new RrfFusion.Route(lexical, 1.0),
                new RrfFusion.Route(vector, 0.7),
                new RrfFusion.Route(block, 0.3)), 60, 0.5);
            List<String> hybrid = fused.stream().map(RrfFusion.Ranked::id).limit(10).toList();
            hybridNdcg += ndcg(hybrid, relevantSet, 10);

            // 用“是否相关”作为精排分数，验证 Position-Aware Blend 能把相关块重新抬回 Top-N。
            Map<String, Double> rerankScores = new LinkedHashMap<>();
            for (var ranked : fused.stream().limit(20).toList()) {
                rerankScores.put(ranked.id(), relevantSet.contains(ranked.id()) ? 1.0 : 0.0);
            }
            List<String> reranked = PositionAwareBlend.blend(fused, rerankScores, 0.6, 0.95)
                .stream().map(PositionAwareBlend.Result::id).limit(10).toList();
            rerankNdcg += ndcg(reranked, relevantSet, 10);
        }
        double bm25 = bm25Ndcg / queries;
        double hybrid = hybridNdcg / queries;
        double rerank = rerankNdcg / queries;
        double improvement = bm25 == 0 ? 0 : (hybrid - bm25) / bm25;
        return new double[]{bm25, hybrid, improvement, rerank};
    }

    private static List<String> route(int size, List<String> noise) {
        return new ArrayList<>(noise.subList(0, size));
    }

    private static List<String> noiseIds(Set<String> relevant, int total, int seed) {
        List<String> noise = new ArrayList<>();
        for (int i = 0; i < total; i++) {
            String id = "d" + i;
            if (!relevant.contains(id)) noise.add(id);
        }
        Collections.shuffle(noise, new Random(seed));
        return noise;
    }

    private static double ndcg(List<String> ranking, Set<String> relevant, int k) {
        double dcg = 0;
        int limit = Math.min(k, ranking.size());
        for (int i = 0; i < limit; i++) {
            if (relevant.contains(ranking.get(i))) dcg += 1.0 / (Math.log(i + 2) / Math.log(2));
        }
        int ideal = Math.min(k, relevant.size());
        double idcg = 0;
        for (int i = 0; i < ideal; i++) idcg += 1.0 / (Math.log(i + 2) / Math.log(2));
        return idcg == 0 ? 0 : dcg / idcg;
    }

    private static double[] unitVector(Random random) {
        double[] values = new double[DIMENSION];
        double norm = 0;
        for (int i = 0; i < DIMENSION; i++) {
            values[i] = random.nextDouble() * 2 - 1;
            norm += values[i] * values[i];
        }
        norm = Math.sqrt(norm);
        for (int i = 0; i < DIMENSION; i++) values[i] /= norm;
        return values;
    }
}
