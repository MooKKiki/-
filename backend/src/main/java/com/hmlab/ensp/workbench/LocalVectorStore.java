package com.hmlab.ensp.workbench;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;

/**
 * 进程内向量索引：v1 为本地哈希基线，v2 为远程 embedding 发布物。
 * 远程向量只接受外部传入的查询向量；本地哈希才支持直接由文本生成向量。
 */
public final class LocalVectorStore {
    public record Hit(String id, double score) {}
    private final Map<String, double[]> vectors;
    private final int dimension;
    private final String provider;

    public LocalVectorStore(List<KnowledgeCatalog.VectorRecord> records, int dimension, String provider) {
        this.dimension = dimension;
        this.provider = provider == null ? "" : provider;
        Map<String, double[]> copy = new HashMap<>();
        for (var record : records) {
            double[] values = new double[dimension];
            for (int i = 0; i < dimension; i++) values[i] = record.values().get(i);
            copy.put(record.id(), values);
        }
        vectors = Map.copyOf(copy);
    }

    public LocalVectorStore(List<KnowledgeCatalog.VectorRecord> records, int dimension) {
        this(records, dimension, "local-hash-v1");
    }

    public boolean available() { return !vectors.isEmpty(); }
    public int dimension() { return dimension; }
    public String provider() { return provider; }
    public boolean localHash() { return "local-hash-v1".equals(provider); }

    /** 文本检索：仅本地哈希向量可用；真实 embedding 必须调用 {@link #search(double[], Set, int, double)}。 */
    public List<Hit> search(String text, Set<String> allowedIds, int limit) {
        if (!localHash() || text == null || text.isBlank()) return List.of();
        return search(embed(text, dimension), allowedIds, limit, 0.30);
    }

    public List<Hit> search(double[] query, Set<String> allowedIds, int limit, double minScore) {
        if (!available() || query == null || query.length != dimension || limit <= 0) return List.of();
        var hits = new ArrayList<Hit>();
        for (var entry : vectors.entrySet()) {
            if (allowedIds != null && !allowedIds.contains(entry.getKey())) continue;
            double score = cosine(query, entry.getValue());
            if (score >= minScore && Double.isFinite(score)) hits.add(new Hit(entry.getKey(), score));
        }
        hits.sort((a, b) -> {
            int byScore = Double.compare(b.score(), a.score());
            return byScore != 0 ? byScore : a.id().compareTo(b.id());
        });
        return hits.size() <= limit ? List.copyOf(hits) : List.copyOf(hits.subList(0, limit));
    }

    public static double[] embed(String text, int dimension) {
        double[] result = new double[dimension];
        for (int i = 0; i < dimension; i++) {
            byte[] digest = digest(("local-hash-v1:" + i + ":" + text).getBytes(StandardCharsets.UTF_8));
            result[i] = (digest[0] & 0xff) / 127.5 - 1.0;
        }
        double norm = 0;
        for (double value : result) norm += value * value;
        norm = Math.sqrt(norm);
        if (norm == 0) norm = 1;
        for (int i = 0; i < result.length; i++) result[i] /= norm;
        return result;
    }

    private static byte[] digest(byte[] bytes) {
        try { return MessageDigest.getInstance("SHA-256").digest(bytes); }
        catch (Exception ex) { throw new IllegalStateException("SHA-256 unavailable", ex); }
    }
    private static double cosine(double[] a, double[] b) {
        double dot = 0, na = 0, nb = 0;
        for (int i = 0; i < a.length; i++) { dot += a[i] * b[i]; na += a[i] * a[i]; nb += b[i] * b[i]; }
        return na == 0 || nb == 0 ? 0 : dot / Math.sqrt(na * nb);
    }
}
