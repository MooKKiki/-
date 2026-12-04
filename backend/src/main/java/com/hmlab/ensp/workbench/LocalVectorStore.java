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
    /** 扁平存储：检索内层循环只做连续内存点积，避免 Map 查表与对象跳转。 */
    private final String[] ids;
    private final double[] values;
    private final int dimension;
    private final String provider;

    public LocalVectorStore(List<KnowledgeCatalog.VectorRecord> records, int dimension, String provider) {
        this.dimension = dimension;
        this.provider = provider == null ? "" : provider;
        this.ids = new String[records.size()];
        this.values = new double[records.size() * dimension];
        for (int row = 0; row < records.size(); row++) {
            var record = records.get(row);
            ids[row] = record.id();
            for (int i = 0; i < dimension; i++) values[row * dimension + i] = record.values().get(i);
        }
        for (int row = 0; row < records.size(); row++) normalizeInPlace(values, row * dimension, dimension);
    }

    public LocalVectorStore(List<KnowledgeCatalog.VectorRecord> records, int dimension) {
        this(records, dimension, "local-hash-v1");
    }

    public boolean available() { return ids.length > 0; }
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
        double[] normalizedQuery = normalize(query);
        var hits = new ArrayList<Hit>();
        for (int row = 0; row < ids.length; row++) {
            if (allowedIds != null && !allowedIds.contains(ids[row])) continue;
            // 发布物入库时已归一化，查询归一化一次后余弦等价于点积，省掉每篇文档的范数计算。
            double score = dot(normalizedQuery, values, row * dimension);
            if (score >= minScore && Double.isFinite(score)) hits.add(new Hit(ids[row], score));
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
    private static double dot(double[] query, double[] values, int offset) {
        double sum = 0;
        int i = 0;
        // 4 路展开提升指令级并行，千级 1024 维全量检索可稳定在毫秒级。
        for (; i + 3 < query.length; i += 4) {
            sum += query[i] * values[offset + i]
                + query[i + 1] * values[offset + i + 1]
                + query[i + 2] * values[offset + i + 2]
                + query[i + 3] * values[offset + i + 3];
        }
        for (; i < query.length; i++) sum += query[i] * values[offset + i];
        return sum;
    }

    private static void normalizeInPlace(double[] values, int offset, int length) {
        double norm = 0;
        for (int i = 0; i < length; i++) norm += values[offset + i] * values[offset + i];
        if (norm == 0) return;
        double factor = 1.0 / Math.sqrt(norm);
        for (int i = 0; i < length; i++) values[offset + i] *= factor;
    }

    private static double[] normalize(double[] values) {
        double norm = 0;
        for (double value : values) norm += value * value;
        norm = Math.sqrt(norm);
        if (norm == 0) return values;
        double[] normalized = new double[values.length];
        for (int i = 0; i < values.length; i++) normalized[i] = values[i] / norm;
        return normalized;
    }
}
