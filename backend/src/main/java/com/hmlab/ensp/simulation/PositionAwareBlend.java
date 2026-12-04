package com.hmlab.ensp.simulation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Rerank 与 RRF 的位置感知融合。
 *
 * <p>Rerank 模型通常只对 Top-N 重新打分，直接用它覆盖 RRF 会丢掉召回阶段的稳定性。
 * 这里把两路分数归一化后加权：Rerank 分数决定“谁更相关”，RRF 分数按原名次做位置衰减，
 * 保留“谁更稳”的信息，避免低位结果因单次重排抖动而大幅跃迁。</p>
 */
public final class PositionAwareBlend {

    private PositionAwareBlend() {
    }

    public record Result(String id, double score) {
    }

    public static List<Result> blend(List<RrfFusion.Ranked> rrfRanked,
                                     Map<String, Double> rerankScores,
                                     double rerankWeight,
                                     double positionDecay) {
        if (rrfRanked == null || rrfRanked.isEmpty()) {
            return List.of();
        }
        if (rerankScores == null || rerankScores.isEmpty()) {
            List<Result> unchanged = new ArrayList<>(rrfRanked.size());
            for (RrfFusion.Ranked ranked : rrfRanked) {
                unchanged.add(new Result(ranked.id(), ranked.score()));
            }
            return unchanged;
        }
        double weight = Math.max(0.0, Math.min(1.0, rerankWeight));
        double decay = Math.max(0.0, Math.min(1.0, positionDecay));

        double minRrf = Double.POSITIVE_INFINITY;
        double maxRrf = Double.NEGATIVE_INFINITY;
        for (RrfFusion.Ranked ranked : rrfRanked) {
            minRrf = Math.min(minRrf, ranked.score());
            maxRrf = Math.max(maxRrf, ranked.score());
        }
        double minRerank = Double.POSITIVE_INFINITY;
        double maxRerank = Double.NEGATIVE_INFINITY;
        for (double score : rerankScores.values()) {
            minRerank = Math.min(minRerank, score);
            maxRerank = Math.max(maxRerank, score);
        }

        Map<String, Integer> originalOrder = new HashMap<>();
        List<Result> blended = new ArrayList<>(rrfRanked.size());
        for (int rank = 0; rank < rrfRanked.size(); rank++) {
            RrfFusion.Ranked ranked = rrfRanked.get(rank);
            originalOrder.putIfAbsent(ranked.id(), rank);
            double rrfNorm = normalize(ranked.score(), minRrf, maxRrf);
            double rerankNorm = normalize(rerankScores.getOrDefault(ranked.id(), 0.0), minRerank, maxRerank);
            double positionWeight = Math.pow(decay, rank);
            double score = weight * rerankNorm + (1.0 - weight) * rrfNorm * positionWeight;
            blended.add(new Result(ranked.id(), score));
        }
        blended.sort((left, right) -> {
            int byScore = Double.compare(right.score(), left.score());
            return byScore != 0 ? byScore
                    : Integer.compare(originalOrder.getOrDefault(left.id(), 0), originalOrder.getOrDefault(right.id(), 0));
        });
        return blended;
    }

    private static double normalize(double value, double min, double max) {
        if (!Double.isFinite(min) || !Double.isFinite(max) || max <= min) {
            return value > 0 ? 1.0 : 0.0;
        }
        return Math.max(0.0, Math.min(1.0, (value - min) / (max - min)));
    }
}
