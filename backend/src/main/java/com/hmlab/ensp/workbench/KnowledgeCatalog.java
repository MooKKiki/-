package com.hmlab.ensp.workbench;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import java.util.regex.Pattern;

/** Loads one immutable, hash-checked knowledge release from application resources. */
@Component
public class KnowledgeCatalog {
    public record Device(String id, String name, String kind, List<String> interfaces) {}
    public record Level(String id, String title, String projectId, List<Device> devices,
                        int stepCount, int chunkCount, List<String> issues,
                        String topologyStatus, String contentStatus, String behaviorStatus,
                        boolean passable, List<String> requiredTaskIds) {}
    public record Chunk(String id, String levelId, String deviceId, String type, String content,
                        String reviewStatus, String source, List<String> commands, List<String> entities) {}
    public record Step(String id, String levelId, String deviceId, int order, String command,
                       String raw, String requiredView, String context, String reviewStatus,
                       String source, String chunkId) {}
    public record TopologyNode(String id, String role, String name, List<String> interfaces) {}
    public record TopologyEdge(String fromNode, String fromInterface, String toNode, String toInterface,
                               String kind, String status) {}
    public record Topology(String id, String levelId, String version, String status,
                           List<TopologyNode> nodes, List<TopologyEdge> edges,
                           List<String> invariants, List<String> sourceRefs) {}
    public record Task(String id, String levelId, String actionId, String title, int order,
                       List<String> prerequisiteIds, String status, String topologyId) {}
    public record CommandSpec(String id, String actionId, String taskId, String levelId,
                              String deviceId, String command, String requiredView,
                              List<String> prerequisiteIds, List<String> effects,
                              String executionSupport, String reviewStatus) {}
    public record VectorRecord(String id, List<Double> values, String contentHash,
                               String provider, String model) {}

    private static final int VECTOR_DIMENSION = 128;
    private final List<Level> levels;
    private final List<Chunk> chunks;
    private final List<Step> steps;
    private final List<Topology> topologies;
    private final List<Task> tasks;
    private final List<CommandSpec> commandSpecs;
    private final String version;
    private final LocalVectorStore vectorStore;

    public KnowledgeCatalog(ObjectMapper mapper) {
        try {
            JsonNode manifest = mapper.readTree(bytes("manifest.json"));
            version = requiredText(manifest, "version");
            JsonNode embedding = manifest.path("embedding");
            if (!"local-hash-v1".equals(embedding.path("provider").asText())
                    || embedding.path("dimension").asInt() != VECTOR_DIMENSION) {
                throw new IllegalStateException("Unsupported knowledge embedding metadata");
            }
            Set<String> expected = Set.of("levels.json", "steps.jsonl", "chunks.jsonl",
                    "topology.jsonl", "tasks.jsonl", "command-specs.jsonl", "vectors.jsonl");
            Set<String> actual = new HashSet<>();
            manifest.path("files").fieldNames().forEachRemaining(actual::add);
            if (!actual.equals(expected)) throw new IllegalStateException("Knowledge release file set mismatch");
            for (String file : expected) {
                String expectedHash = manifest.path("files").path(file).asText();
                if (!sha256(bytes(file)).equals(expectedHash)) throw new IllegalStateException("Knowledge hash mismatch: " + file);
            }
            levels = List.of(mapper.readValue(bytes("levels.json"), Level[].class));
            chunks = readLines(mapper, "chunks.jsonl", Chunk.class);
            steps = readLines(mapper, "steps.jsonl", Step.class);
            topologies = readLines(mapper, "topology.jsonl", Topology.class);
            tasks = readLines(mapper, "tasks.jsonl", Task.class);
            commandSpecs = readLines(mapper, "command-specs.jsonl", CommandSpec.class);
            List<VectorRecord> vectors = readLines(mapper, "vectors.jsonl", VectorRecord.class);
            validateVectors(vectors, chunks);
            vectorStore = new LocalVectorStore(vectors, VECTOR_DIMENSION);
        } catch (Exception ex) {
            throw new IllegalStateException("Cannot load verified knowledge release files", ex);
        }
    }

    private static String requiredText(JsonNode node, String field) {
        String value = node.path(field).asText("");
        if (value.isBlank()) throw new IllegalStateException("Missing manifest field: " + field);
        return value;
    }
    private static String sha256(byte[] bytes) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
    }
    private <T> List<T> readLines(ObjectMapper mapper, String file, Class<T> type) throws IOException {
        List<T> result = new ArrayList<>();
        for (String line : new String(bytes(file), StandardCharsets.UTF_8).split("\\R")) {
            if (!line.isBlank()) result.add(mapper.readValue(line, type));
        }
        return List.copyOf(result);
    }
    private static void validateVectors(List<VectorRecord> vectors, List<Chunk> chunks) throws Exception {
        Set<String> chunkIds = chunks.stream().map(Chunk::id).collect(java.util.stream.Collectors.toSet());
        if (vectors.size() != chunks.size()) throw new IllegalStateException("Vector/chunk count mismatch");
        Set<String> seen = new HashSet<>();
        for (VectorRecord vector : vectors) {
            if (!chunkIds.contains(vector.id()) || !seen.add(vector.id()) || vector.values().size() != VECTOR_DIMENSION) {
                throw new IllegalStateException("Invalid vector record: " + vector.id());
            }
            for (Double value : vector.values()) if (value == null || !Double.isFinite(value)) {
                throw new IllegalStateException("Non-finite vector value: " + vector.id());
            }
        }
    }
    private byte[] bytes(String file) throws IOException {
        try (var input = getClass().getResourceAsStream("/knowledge/v1/" + file)) {
            if (input == null) throw new IOException("Missing knowledge release file: " + file);
            return input.readAllBytes();
        }
    }
    public String version() { return version; }
    public List<Level> levels() { return levels; }
    public List<Chunk> chunks() { return chunks; }
    public List<Step> steps() { return steps; }
    public List<Topology> topologies() { return topologies; }
    public List<Task> tasks() { return tasks; }
    public List<CommandSpec> commandSpecs() { return commandSpecs; }
    public LocalVectorStore vectorStore() { return vectorStore; }
    public Level level(String id) { return levels.stream().filter(l -> l.id().equals(id)).findFirst()
            .orElseThrow(() -> new IllegalArgumentException("实验不存在。")); }
    public Device device(String level, String id) { return level(level).devices().stream().filter(d -> d.id().equals(id))
            .findFirst().orElseThrow(() -> new IllegalArgumentException("当前实验中没有该设备。")); }
    private Set<String> terms(String value) {
        var result = new HashSet<String>();
        var matcher = Pattern.compile("[a-z0-9]+(?:[./-][a-z0-9]+)*|[\\p{IsHan}]{1,2}")
                .matcher(value.toLowerCase(Locale.ROOT));
        while (matcher.find()) result.add(matcher.group());
        return result;
    }
    /** Lightweight catalog search used by the existing read-only workbench endpoint. */
    public List<Chunk> search(String level, String device, String query, boolean verifiedOnly) {
        device(level, device);
        if (query == null || query.isBlank()) return List.of();
        if (query.length() > 2000) throw new IllegalArgumentException("检索文字过长。");
        var tokens = terms(query);
        if (tokens.isEmpty()) return List.of();
        record Scored(Chunk chunk, long score) {}
        return chunks.stream().filter(c -> c.levelId().equals(level)
                        && (c.deviceId().isEmpty() || c.deviceId().equals(device)))
                .filter(c -> !verifiedOnly || "verified".equals(c.reviewStatus()))
                .filter(c -> !"conflict".equals(c.reviewStatus()))
                .map(c -> {
                    long score = tokens.stream().filter(terms(c.content())::contains).count();
                    if (c.commands().stream().anyMatch(cmd -> cmd.equalsIgnoreCase(query.trim()))) score += 20;
                    return new Scored(c, score);
                }).filter(c -> c.score() > 0)
                .sorted(Comparator.comparingLong(Scored::score).reversed().thenComparing(c -> c.chunk().id()))
                .limit(6).map(Scored::chunk).toList();
    }
}
