package com.hmlab.ensp.simulation;

import com.hmlab.ensp.workbench.KnowledgeCatalog.CommandSpec;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Set;
import static org.assertj.core.api.Assertions.*;

/** 确定性顺序门禁测试：A→B→C 依赖、视图门、未知命令与幂等提交，全部不依赖模型与检索。 */
class CommandOrderValidatorTest {
    private static CommandOrderValidator validator;

    private static CommandSpec spec(String action, String command, String view, List<String> prereq) {
        return new CommandSpec(action + "-spec", action, action + "-task", "p03-l01", "R1",
            command, view, prereq, List.of(), "supported", "verified");
    }

    @BeforeAll static void build() {
        // A: system-view（用户视图）→ B: vlan 10（系统视图，依赖 A）→ C: display vlan（依赖 B）
        validator = new CommandOrderValidator(List.of(
            spec("A", "system-view", "USER", List.of()),
            spec("B", "vlan 10", "SYSTEM", List.of("A")),
            spec("C", "display vlan", "SYSTEM", List.of("B"))));
    }

    @Test void acceptsFirstActionAndAdvancesRevision() {
        var r = validator.validate("p03-l01", "R1", "USER", "system-view", Set.of(), 12);
        assertThat(r.accepted()).isTrue();
        assertThat(r.code()).isEqualTo("OK");
        assertThat(r.stateChanged()).isTrue();
        assertThat(r.revision()).isEqualTo(13);
        assertThat(r.completedActions()).containsExactly("A");
    }

    /** B 依赖 A：A 未完成时 revision 与已完成集合都不许变化。 */
    @Test void rejectsOutOfOrderCommandWithoutTouchingRevision() {
        var r = validator.validate("p03-l01", "R1", "SYSTEM", "vlan 10", Set.of(), 12);
        assertThat(r.accepted()).isFalse();
        assertThat(r.code()).isEqualTo("ORDER_ERROR");
        assertThat(r.attemptedActionId()).isEqualTo("B");
        assertThat(r.prerequisiteIds()).containsExactly("A");
        assertThat(r.nextAllowedActions()).contains("A");
        assertThat(r.stateChanged()).isFalse();
        assertThat(r.revision()).isEqualTo(12);
        assertThat(r.completedActions()).isEmpty();
    }

    @Test void acceptsDependencyAfterPrerequisiteCompleted() {
        var r = validator.validate("p03-l01", "R1", "SYSTEM", "vlan 10", Set.of("A"), 13);
        assertThat(r.accepted()).isTrue();
        assertThat(r.completedActions()).contains("A", "B");
    }

    @Test void rejectsUnknownCommand() {
        var r = validator.validate("p03-l01", "R1", "USER", "telnet 10.0.0.1", Set.of(), 5);
        assertThat(r.accepted()).isFalse();
        assertThat(r.code()).isEqualTo("UNKNOWN_COMMAND");
        assertThat(r.revision()).isEqualTo(5);
    }

    /** 视图已知且不匹配注册要求：VIEW_ERROR，不算顺序错误。 */
    @Test void rejectsCommandInWrongView() {
        var r = validator.validate("p03-l01", "R1", "INTERFACE", "system-view", Set.of(), 7);
        assertThat(r.accepted()).isFalse();
        assertThat(r.code()).isEqualTo("VIEW_ERROR");
        assertThat(r.revision()).isEqualTo(7);
    }

    /** 视图未知（空串）时不发明视图拒绝，只按依赖判定。 */
    @Test void blankViewSkipsViewGate() {
        var r = validator.validate("p03-l01", "R1", "", "vlan 10", Set.of("A"), 13);
        assertThat(r.accepted()).isTrue();
        assertThat(r.code()).isEqualTo("OK");
    }

    /** 重复提交已完成动作：接受但幂等，不重复推进 revision。 */
    @Test void completedActionIsIdempotent() {
        var r = validator.validate("p03-l01", "R1", "USER", "system-view", Set.of("A"), 13);
        assertThat(r.accepted()).isTrue();
        assertThat(r.code()).isEqualTo("OK");
        assertThat(r.message()).isEqualTo("该步骤已完成。");
        assertThat(r.stateChanged()).isFalse();
        assertThat(r.revision()).isEqualTo(13);
        assertThat(r.completedActions()).containsExactly("A");
    }

    /** 机房别名设备（SW1）不在注册表内：回退到关卡级匹配，顺序判定不失效。 */
    @Test void fallsBackToLevelScopeForUnknownDeviceAlias() {
        var r = validator.validate("p03-l01", "SW1", "SYSTEM", "vlan 10", Set.of(), 4);
        assertThat(r.accepted()).isFalse();
        assertThat(r.code()).isEqualTo("ORDER_ERROR");
        assertThat(r.prerequisiteIds()).containsExactly("A");
    }

    /** 参数差异视为不同命令：精确匹配，不做相似替换。 */
    @Test void doesNotSubstituteSimilarCommands() {
        var r = validator.validate("p03-l01", "R1", "SYSTEM", "vlan 20", Set.of("A"), 13);
        assertThat(r.code()).isEqualTo("UNKNOWN_COMMAND");
    }
}
