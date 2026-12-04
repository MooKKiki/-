package com.hmlab.ensp.gateway;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hmlab.ensp.gateway.GatewayTypes.ChatMessage;
import com.hmlab.ensp.gateway.GatewayTypes.DeviceSpec;
import com.hmlab.ensp.gateway.GatewayTypes.SceneRequest;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.function.Function;
import static org.assertj.core.api.Assertions.assertThat;

/** 上下文压缩测试：触发边界、最近 K 轮保留、确定性摘要、LLM 合并校验与降级。 */
class ContextCompressorTest {
    private static final int WINDOW = 20000;
    private static final String SNAPSHOT = "【当前拓扑快照】\nR1 | ROUTER";
    private static final String CURRENT = "设备：R1\n命令：display version";
    private final ObjectMapper mapper = new ObjectMapper();

    private SessionStore.LabSession session() {
        var store = new SessionStore();
        var scene = new SceneRequest("静态路由实验", "", List.of(
            new DeviceSpec("R1", "AR1", "ROUTER", List.of("GigabitEthernet0/0/0"),
                "", "", "", null, null, null, List.of(), List.of()),
            new DeviceSpec("R2", "AR1", "ROUTER", List.of("GigabitEthernet0/0/1"),
                "", "", "", null, null, null, List.of(), List.of())), List.of());
        return store.create(scene, "{}");
    }

    private GatewayModel model(boolean configured, Function<String, String> onSummary) {
        return new GatewayModel() {
            public boolean configured() { return configured; }
            public String model() { return "test-model"; }
            public String reply(String system, List<ChatMessage> history) {
                if (system == GatewayPrompt.SUMMARY)
                    return onSummary.apply(history.get(history.size() - 1).content());
                return "ok\n[JUDGEMENT] OK";
            }
        };
    }

    private ContextCompressor compressor(GatewayModel model) {
        return new ContextCompressor(model, mapper, WINDOW, true, 0.8, 12, 4, 6000, 65536);
    }

    private ContextCompressor disabledModelCompressor() {
        return compressor(model(false, input -> "{}"));
    }

    private static void addTurn(SessionStore.LabSession s, String command, String verdict, String reason) {
        s.history.add(new ChatMessage("user", "设备：R1\n命令：" + command));
        s.history.add(new ChatMessage("assistant",
            "x".repeat(1000) + "\n[JUDGEMENT] " + verdict + " " + reason));
    }

    /** 追加足够多轮（每轮含 1000 字符回显），使上下文超过 80% 触发线。 */
    private static void addManyTurns(SessionStore.LabSession s, int turns, int offset) {
        for (int i = 0; i < turns; i++) addTurn(s, "cmd-" + (offset + i), "OK", "");
    }

    @Test void belowThresholdKeepsFullHistory() {
        var s = session();
        addTurn(s, "sysname R1", "OK", "");
        var asm = new ContextCompressor(model(false, in -> "{}"), mapper, 10_000_000, true, 0.8, 12, 4, 6000, 65536)
            .prepare(s, SNAPSHOT, CURRENT);
        assertThat(asm.compressed()).isFalse();
        assertThat(s.compressedUpTo).isZero();
        assertThat(s.history).hasSize(2);
    }

    @Test void compressesAndKeepsRecentTurns() {
        var s = session();
        addTurn(s, "sysname R1", "OK", "");
        addManyTurns(s, 59, 1);
        int before = s.history.size();
        var asm = disabledModelCompressor().prepare(s, SNAPSHOT, CURRENT);

        assertThat(asm.compressed()).isTrue();
        assertThat(s.history).hasSize(before);                       // 原文不删除
        assertThat(s.compressedUpTo).isBetween(1, before - 1);
        assertThat(s.history.get(s.compressedUpTo).role()).isEqualTo("user");   // cut 对齐 user 边界
        assertThat(asm.messages().getLast().content()).isEqualTo(CURRENT);
        assertThat(asm.messages()).anyMatch(m -> m.content().startsWith(ContextSummary.SUMMARY_PREFIX));
        assertThat(asm.beforeTokens()).isGreaterThan(asm.afterTokens());
        // 最后 keep-recent-turns(12) 轮原文完整保留
        int expectedFrom = s.compressedUpTo;
        assertThat(s.history.size() - expectedFrom).isEqualTo(24);
    }

    @Test void deterministicDigestKeepsConfigAndFailures() {
        var s = session();
        addTurn(s, "sysname R1", "OK", "");
        addTurn(s, "ip address 10.1.1.1 255.255.255.0", "ERROR", "当前不在接口视图");
        addManyTurns(s, 58, 2);
        disabledModelCompressor().prepare(s, SNAPSHOT, CURRENT);

        ContextSummary summary = ContextSummary.tryParse(s.summaryJson, mapper);
        assertThat(summary).isNotNull();
        assertThat(summary.devices().get("R1")).contains("sysname R1");
        assertThat(summary.failures())
            .anyMatch(f -> "ip address 10.1.1.1 255.255.255.0".equals(f.command())
                && "ERROR".equals(f.verdict()) && "当前不在接口视图".equals(f.reason()));
    }

    @Test void llmCannotDeleteDeterministicFacts() {
        var s = session();
        addTurn(s, "sysname R1", "OK", "");
        addManyTurns(s, 59, 1);
        var model = model(true, in -> "{\"version\":1,\"goal\":\"静态路由\",\"devices\":{},"
            + "\"failures\":[],\"pending\":[],\"narrative\":\"进展顺利\"}");
        compressor(model).prepare(s, SNAPSHOT, CURRENT);

        ContextSummary summary = ContextSummary.tryParse(s.summaryJson, mapper);
        assertThat(summary.goal()).isEqualTo("静态路由");
        assertThat(summary.narrative()).isEqualTo("进展顺利");
        assertThat(summary.devices().get("R1")).contains("sysname R1");   // LLM 删除无效
    }

    @Test void llmFabricatedIdentifiersAreRejected() {
        var s = session();
        addTurn(s, "sysname R1", "OK", "");
        addManyTurns(s, 59, 1);
        var model = model(true, in -> "{\"version\":1,\"goal\":\"\",\"devices\":{},"
            + "\"failures\":[],\"pending\":[\"为 R2 配置 192.0.2.99\"],"
            + "\"narrative\":\"R1 已配置 192.0.2.99\"}");
        compressor(model).prepare(s, SNAPSHOT, CURRENT);

        ContextSummary summary = ContextSummary.tryParse(s.summaryJson, mapper);
        assertThat(summary.pending()).isEmpty();                       // 虚构 IP 的待办被剔除
        assertThat(summary.narrative()).doesNotContain("192.0.2.99");  // 虚构 IP 的叙述降级
        assertThat(summary.devices().get("R1")).contains("sysname R1");
    }

    @Test void llmFailureFallsBackToDigest() {
        var s = session();
        addTurn(s, "sysname R1", "OK", "");
        addManyTurns(s, 59, 1);
        GatewayModel broken = new GatewayModel() {
            public boolean configured() { return true; }
            public String model() { return "test-model"; }
            public String reply(String system, List<ChatMessage> history) {
                throw new RuntimeException("boom");
            }
        };
        var asm = compressor(broken).prepare(s, SNAPSHOT, CURRENT);
        assertThat(asm.compressed()).isTrue();
        ContextSummary summary = ContextSummary.tryParse(s.summaryJson, mapper);
        assertThat(summary.devices().get("R1")).contains("sysname R1");
    }

    @Test void repeatedCompressionComesFromHistoryWithoutDrift() {
        var s = session();
        addTurn(s, "sysname R1", "OK", "");
        addManyTurns(s, 59, 1);
        var compressor = disabledModelCompressor();
        compressor.prepare(s, SNAPSHOT, CURRENT);
        assertThat(s.compressedUpTo).isGreaterThan(0);

        addManyTurns(s, 60, 100);                                       // 继续执行，再次超预算
        compressor.prepare(s, SNAPSHOT, CURRENT);
        ContextSummary summary = ContextSummary.tryParse(s.summaryJson, mapper);
        assertThat(summary.devices().get("R1")).contains("sysname R1");   // 早期事实未漂移
    }

    @Test void renderedSummaryDropsDeletedDevice() {
        var s = session();
        addTurn(s, "sysname R1", "OK", "");
        addManyTurns(s, 59, 1);
        disabledModelCompressor().prepare(s, SNAPSHOT, CURRENT);

        s.updateScene(new SceneRequest("静态路由实验", "", List.of(
            new DeviceSpec("R2", "AR1", "ROUTER", List.of("GigabitEthernet0/0/1"),
                "", "", "", null, null, null, List.of(), List.of())), List.of()), "{}");
        var asm = disabledModelCompressor().prepare(s, SNAPSHOT, CURRENT);

        String rendered = asm.messages().stream()
            .map(ChatMessage::content)
            .filter(c -> c.startsWith(ContextSummary.SUMMARY_PREFIX))
            .findFirst().orElse("");
        assertThat(rendered).isNotBlank().doesNotContain("R1：");
    }
}
