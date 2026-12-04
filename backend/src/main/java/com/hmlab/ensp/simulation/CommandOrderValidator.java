package com.hmlab.ensp.simulation;

import com.hmlab.ensp.workbench.KnowledgeCatalog;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.*;

/**
 * Deterministic command gate. RAG can explain a rejection but never decides it.
 * Specs are indexed by (level, device) with a level-wide fallback, so a gateway
 * scene whose device aliases differ from the textbook ids still gets order checks.
 * A blank view means "view unknown": the VIEW_ERROR gate is skipped instead of
 * inventing a rejection the session prompt cannot prove.
 */
@Component
public final class CommandOrderValidator {
    public record Result(boolean accepted, String code, String message, String attemptedActionId,
                         List<String> prerequisiteIds, List<String> nextAllowedActions,
                         boolean stateChanged, long revision, Set<String> completedActions) {}

    private final Map<String, List<KnowledgeCatalog.CommandSpec>> byScope = new HashMap<>();
    private final Map<String, List<KnowledgeCatalog.CommandSpec>> byLevel = new HashMap<>();

    @Autowired
    public CommandOrderValidator(KnowledgeCatalog catalog) {
        this(Objects.requireNonNull(catalog).commandSpecs());
    }
    public CommandOrderValidator(List<KnowledgeCatalog.CommandSpec> specs) {
        Objects.requireNonNull(specs);
        for (var spec : specs) {
            byScope.computeIfAbsent(spec.levelId() + "\u0000" + spec.deviceId(), k -> new ArrayList<>()).add(spec);
            byLevel.computeIfAbsent(spec.levelId(), k -> new ArrayList<>()).add(spec);
        }
    }
    public Result validate(String levelId, String deviceId, String view, String command, Set<String> completedActions, long revision) {
        Set<String> completed = completedActions == null ? Set.of() : Set.copyOf(completedActions);
        List<KnowledgeCatalog.CommandSpec> specs = specsFor(levelId, deviceId);
        String normalized = normalize(command);
        String givenView = view == null ? "" : view.trim();
        List<KnowledgeCatalog.CommandSpec> matches = specs.stream()
                .filter(s -> normalize(s.command()).equals(normalized)).toList();
        if (matches.isEmpty()) return rejected("UNKNOWN_COMMAND", "当前关卡没有注册该命令。", "", List.of(), specs, completed, revision);
        // 同一命令在本关卡可能注册在多台设备/视图下：先取视图与前置全部满足的注册项。
        List<KnowledgeCatalog.CommandSpec> viewOk = matches.stream().filter(s -> viewAllows(s, givenView)).toList();
        if (viewOk.isEmpty()) {
            var blocked = matches.get(0);
            String required = blocked.requiredView() == null || blocked.requiredView().isBlank()
                ? "" : "（需在 " + blocked.requiredView() + " 视图执行）";
            return rejected("VIEW_ERROR", "当前视图不允许执行该命令" + required + "。",
                blocked.actionId(), blocked.prerequisiteIds(), specs, completed, revision);
        }
        var ready = viewOk.stream()
                .filter(s -> s.prerequisiteIds().stream().allMatch(completed::contains))
                .findFirst();
        if (ready.isPresent()) {
            var current = ready.get();
            if (completed.contains(current.actionId()))
                return new Result(true, "OK", "该步骤已完成。", current.actionId(), List.of(), next(specs, completed), false, revision, completed);
            Set<String> nextCompleted = new LinkedHashSet<>(completed); nextCompleted.add(current.actionId());
            return new Result(true, "OK", "命令顺序校验通过。", current.actionId(), List.of(), next(specs, nextCompleted), true, revision + 1, Set.copyOf(nextCompleted));
        }
        // 全部候选都缺前置：报缺失最少的那一项，跳步结论与 revision 保持不动。
        var blocked = viewOk.stream()
                .min(Comparator.comparingInt(s -> (int) s.prerequisiteIds().stream().filter(id -> !completed.contains(id)).count()))
                .orElseThrow();
        List<String> missing = blocked.prerequisiteIds().stream().filter(id -> !completed.contains(id)).toList();
        return rejected("ORDER_ERROR", "请先完成前置步骤后再执行该命令。", blocked.actionId(), missing, specs, completed, revision);
    }
    private List<KnowledgeCatalog.CommandSpec> specsFor(String levelId, String deviceId) {
        var scoped = byScope.getOrDefault(levelId + "\u0000" + deviceId, List.of());
        return scoped.isEmpty() ? byLevel.getOrDefault(levelId, List.of()) : scoped;
    }
    private static boolean viewAllows(KnowledgeCatalog.CommandSpec spec, String givenView) {
        return givenView.isEmpty() || spec.requiredView() == null || spec.requiredView().isBlank()
                || spec.requiredView().equalsIgnoreCase(givenView);
    }
    private Result rejected(String code, String message, String actionId, List<String> prerequisites, List<KnowledgeCatalog.CommandSpec> specs, Set<String> completed, long revision) {
        return new Result(false, code, message, actionId, List.copyOf(prerequisites), next(specs, completed), false, revision, completed);
    }
    private List<String> next(List<KnowledgeCatalog.CommandSpec> specs, Set<String> completed) {
        return specs.stream().filter(s -> !completed.contains(s.actionId())).filter(s -> s.prerequisiteIds().stream().allMatch(completed::contains)).map(KnowledgeCatalog.CommandSpec::actionId).distinct().limit(8).toList();
    }
    /** 命令归一化：常见缩写（int/interface、dis/display、g0/0/1/GigabitEthernet0/0/1）与空白、大小写一并抹平。 */
    private static String normalize(String command) {
        return command == null ? ""
            : SimulationRetriever.normalizeAliases(command).trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }
}
