package com.hmlab.ensp.gateway;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hmlab.ensp.gateway.GatewayTypes.ChatMessage;
import java.util.*;

/**
 * 会话历史摘要：压缩后代表 history[0, compressedUpTo) 的结构化事实。
 * devices / failures 以确定性解析为准，goal / narrative / pending 可由 LLM 补充；
 * 渲染时按当前场景过滤已删除设备，并标注“仅作参考、冲突以快照为准”。
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ContextSummary(int version, String goal, Map<String, List<String>> devices,
                             List<Failure> failures, List<String> pending, String narrative,
                             int sourceTurns, long updatedAt) {

    /** 一条失败/被拒操作。 */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Failure(String device, String command, String verdict, String reason) {}

    /** 摘要消息的固定前缀，用于上下文占用统计时把摘要段与普通历史区分开。 */
    static final String SUMMARY_PREFIX = "【历史摘要";

    public static ContextSummary empty() {
        return new ContextSummary(1, "", Map.of(), List.of(), List.of(), "", 0, 0L);
    }

    /** 解析摘要 JSON；null / 空 / 非法 JSON 返回 null，由调用方降级为确定性摘要。 */
    public static ContextSummary tryParse(String json, ObjectMapper mapper) {
        if (json == null || json.isBlank()) return null;
        try {
            ContextSummary raw = mapper.readValue(json, ContextSummary.class);
            if (raw == null) return null;
            return new ContextSummary(
                raw.version() <= 0 ? 1 : raw.version(),
                raw.goal() == null ? "" : raw.goal(),
                raw.devices() == null ? Map.of() : raw.devices(),
                raw.failures() == null ? List.of() : raw.failures(),
                raw.pending() == null ? List.of() : raw.pending(),
                raw.narrative() == null ? "" : raw.narrative(),
                raw.sourceTurns(), raw.updatedAt());
        } catch (Exception e) {
            return null;
        }
    }

    public String toJson(ObjectMapper mapper) {
        try { return mapper.writeValueAsString(this); }
        catch (Exception e) { return "{}"; }
    }

    /** 按设备事实条数 / 失败条数 / 是否保留叙述生成裁剪后的副本。 */
    public ContextSummary limited(int factsPerDevice, int maxFailures, boolean keepNarrative) {
        Map<String, List<String>> limitedDevices = new LinkedHashMap<>();
        for (var e : devices.entrySet()) {
            List<String> facts = e.getValue() == null ? List.of() : e.getValue();
            limitedDevices.put(e.getKey(), facts.size() <= factsPerDevice
                ? List.copyOf(facts) : List.copyOf(facts.subList(0, Math.max(0, factsPerDevice))));
        }
        List<Failure> limitedFailures = failures.size() <= maxFailures
            ? List.copyOf(failures) : List.copyOf(failures.subList(failures.size() - Math.max(0, maxFailures), failures.size()));
        return new ContextSummary(version, goal, limitedDevices, limitedFailures, pending,
            keepNarrative ? narrative : "", sourceTurns, updatedAt);
    }

    /**
     * 渲染为注入模型的一条摘要消息；aliveDevices 为空表示自由描述模式不过滤。
     * 无任何可渲染事实时返回空串。
     */
    public String render(String sceneName, Set<String> aliveDevices, int compressedTurns, int maxChars) {
        var sb = new StringBuilder();
        sb.append(SUMMARY_PREFIX).append("｜已压缩前 ").append(Math.max(0, compressedTurns))
          .append(" 轮，原文已归档；仅作参考，冲突以快照为准】\n");
        if (sceneName != null && !sceneName.isBlank()) sb.append("实验：").append(sceneName.trim()).append('\n');
        if (goal != null && !goal.isBlank()) sb.append("实验目标：").append(goal.trim()).append('\n');

        Map<String, List<String>> visible = new LinkedHashMap<>();
        for (var e : devices.entrySet()) {
            if (e.getKey() == null || e.getKey().isBlank()) continue;
            if (!aliveDevices.isEmpty() && !aliveDevices.contains(e.getKey().toLowerCase(Locale.ROOT))) continue;
            if (e.getValue() == null || e.getValue().isEmpty()) continue;
            visible.put(e.getKey(), e.getValue());
        }
        if (!visible.isEmpty()) {
            sb.append("设备配置事实：\n");
            for (var e : visible.entrySet())
                sb.append("  ").append(e.getKey()).append("：").append(String.join("; ", e.getValue())).append('\n');
        }

        List<Failure> visibleFailures = new ArrayList<>();
        for (Failure f : failures) {
            if (f == null || f.command() == null || f.command().isBlank()) continue;
            if (!aliveDevices.isEmpty() && f.device() != null && !f.device().isBlank()
                && !aliveDevices.contains(f.device().toLowerCase(Locale.ROOT))) continue;
            visibleFailures.add(f);
        }
        if (!visibleFailures.isEmpty()) {
            sb.append("已拒绝/失败操作：\n");
            for (Failure f : visibleFailures) {
                sb.append("  ").append(f.device() == null || f.device().isBlank() ? "（未知设备）" : f.device())
                  .append("：").append(f.command());
                if (f.verdict() != null && !f.verdict().isBlank()) {
                    sb.append("（").append(f.verdict());
                    if (f.reason() != null && !f.reason().isBlank()) sb.append("：").append(f.reason());
                    sb.append("）");
                }
                sb.append('\n');
            }
        }

        if (pending != null && !pending.isEmpty()) {
            sb.append("待继续：\n");
            for (String p : pending) if (p != null && !p.isBlank()) sb.append("  - ").append(p.trim()).append('\n');
        }

        if (narrative != null && !narrative.isBlank()) sb.append("进展：").append(narrative.trim()).append('\n');

        boolean hasContent = !visible.isEmpty() || !visibleFailures.isEmpty()
            || (pending != null && pending.stream().anyMatch(p -> p != null && !p.isBlank()))
            || (narrative != null && !narrative.isBlank())
            || (goal != null && !goal.isBlank()) || (sceneName != null && !sceneName.isBlank());
        if (!hasContent) return "";

        String text = sb.toString().stripTrailing();
        if (maxChars > 0 && text.length() > maxChars)
            text = text.substring(0, Math.max(0, maxChars)) + "\n…（摘要已截断）";
        return text;
    }

    /** 从确定性摘要构造：保留其设备与失败事实。 */
    public static ContextSummary of(String goal, Map<String, List<String>> devices, List<Failure> failures,
                                    List<String> pending, String narrative, int sourceTurns) {
        return new ContextSummary(1, goal == null ? "" : goal, devices == null ? Map.of() : devices,
            failures == null ? List.of() : failures, pending == null ? List.of() : pending,
            narrative == null ? "" : narrative, sourceTurns, System.currentTimeMillis());
    }

    /** 接口/设备变更后从摘要 JSON 中移除指定设备的事实与失败记录；解析失败原样返回。 */
    public static String withoutDevice(String json, String deviceId) {
        if (json == null || deviceId == null || deviceId.isBlank()) return json;
        ObjectMapper mapper = new ObjectMapper();
        ContextSummary s = tryParse(json, mapper);
        if (s == null) return json;
        Map<String, List<String>> devices = new LinkedHashMap<>(s.devices());
        devices.keySet().removeIf(k -> k.equalsIgnoreCase(deviceId));
        List<Failure> failures = s.failures().stream()
            .filter(f -> f != null && (f.device() == null || !f.device().equalsIgnoreCase(deviceId)))
            .toList();
        ContextSummary filtered = new ContextSummary(s.version(), s.goal(), devices, failures,
            s.pending(), s.narrative(), s.sourceTurns(), System.currentTimeMillis());
        return filtered.toJson(mapper);
    }

    /** 便于装配时复用：把摘要渲染进消息列表。 */
    static void appendTo(List<ChatMessage> messages, String rendered) {
        if (rendered != null && !rendered.isBlank()) messages.add(new ChatMessage("user", rendered));
    }
}
