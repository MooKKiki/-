package com.hmlab.ensp.simulation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 加权倒数排名融合（Weighted RRF）。
 *
 * <p>每一路只贡献“名次”而不贡献原始分数，避免 BM25 与余弦相似度量纲不可比的问题；
 * 首名额外获得 top rank bonus，降低单路召回抖动导致的排序翻转。</p>
 */
public final class RrfFusion {

    private RrfFusion() {
    }

    /** 一路召回结果：按相关度从高到低排列的文档 ID 与相对权重。 */
    public record Route(List<String> ids, double weight) {
        public Route {
            ids = ids == null ? List.of() : List.copyOf(ids);
        }
    }

    /** 融合后的文档与融合分数。 */
    public record Ranked(String id, double score) {
    }

    /**
     * @param routes       多路召回结果
     * @param k            RRF 平滑常数，常用 60
     * @param topRankBonus 首名加成比例，相对于 base RRF 分数；0 表示不加成
     */
    public static List<Ranked> fuse(List<Route> routes, int k, double topRankBonus) {
        int smooth = Math.max(1, k);
        double bonus = Math.max(0.0, topRankBonus);
        Map<String, Double> scores = new LinkedHashMap<>();
        Map<String, Integer> firstSeen = new HashMap<>();
        int order = 0;
        for (Route route : routes) {
            if (route == null || route.ids().isEmpty() || route.weight() == 0.0) {
                continue;
            }
            for (int rank = 0; rank < route.ids().size(); rank++) {
                String id = route.ids().get(rank);
                if (id == null || id.isBlank()) {
                    continue;
                }
                double contribution = route.weight() / (smooth + rank + 1.0);
                if (rank == 0 && bonus > 0.0) {
                    contribution += route.weight() * bonus / (smooth + 1.0);
                }
                scores.merge(id, contribution, Double::sum);
                firstSeen.putIfAbsent(id, order++);
            }
        }
        List<Ranked> ranked = new ArrayList<>(scores.size());
        scores.forEach((id, score) -> ranked.add(new Ranked(id, score)));
        ranked.sort((left, right) -> {
            int byScore = Double.compare(right.score(), left.score());
            return byScore != 0 ? byScore
                    : Integer.compare(firstSeen.getOrDefault(left.id(), 0), firstSeen.getOrDefault(right.id(), 0));
        });
        return ranked;
    }
}
