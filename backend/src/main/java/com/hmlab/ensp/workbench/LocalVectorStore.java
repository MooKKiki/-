package com.hmlab.ensp.workbench;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;

/** In-memory vector store for the versioned local release; replaceable by pgvector/Qdrant later. */
public final class LocalVectorStore {
    public record Hit(String id, double score) {}
    private final Map<String, double[]> vectors;
    private final int dimension;

    public LocalVectorStore(List<KnowledgeCatalog.VectorRecord> records, int dimension) {
        this.dimension = dimension;
        Map<String, double[]> copy = new HashMap<>();
        for (var record : records) {
            double[] values = new double[dimension];
            for (int i = 0; i < dimension; i++) values[i] = record.values().get(i);
            copy.put(record.id(), values);
        }
        vectors = Map.copyOf(copy);
    }

    public boolean available() { return !vectors.isEmpty(); }

    public List<Hit> search(String text, Set<String> allowedIds, int limit) {
        if (!available() || text == null || text.isBlank() || limit <= 0) return List.of();
        double[] query = embed(text, dimension);
        return vectors.entrySet().stream()
                .filter(entry -> allowedIds == null || allowedIds.contains(entry.getKey()))
                .map(entry -> new Hit(entry.getKey(), cosine(query, entry.getValue())))
                // Hash vectors are a deterministic development baseline; keep a conservative
                // similarity floor so unrelated text cannot create evidence by itself.
                .filter(hit -> hit.score() >= 0.30 && Double.isFinite(hit.score()))
                .sorted(Comparator.comparingDouble(Hit::score).reversed().thenComparing(Hit::id))
                .limit(limit).toList();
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
