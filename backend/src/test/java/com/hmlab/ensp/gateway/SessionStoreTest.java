package com.hmlab.ensp.gateway;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hmlab.ensp.gateway.GatewayTypes.ChatMessage;
import com.hmlab.ensp.gateway.GatewayTypes.SceneRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import static org.assertj.core.api.Assertions.*;

/** 会话存储测试：完整保留对话历史，运行期可替换场景，空闲会话被定时回收。 */
class SessionStoreTest {
    private static final SceneRequest SCENE = new SceneRequest("t", "", List.of(), List.of());

    @Test void historyKeepsAllTurns() {
        var store = new SessionStore();
        var s = store.create(SCENE, "{}");
        for (int i = 0; i < 300; i++) s.history.add(new ChatMessage(i % 2 == 0 ? "user" : "assistant", "m" + i));

        assertThat(s.history).hasSize(300);                                  // 不再按轮次裁剪
        assertThat(s.history.getFirst().content()).isEqualTo("m0");          // 最早一轮保留
        assertThat(s.history.getLast().content()).isEqualTo("m299");         // 最近交互保留
    }

    @Test void updateSceneReplacesSceneAndCanonical() {
        var store = new SessionStore();
        var s = store.create(SCENE, "{}");
        var updated = new SceneRequest("t2", "p03-l01", List.of(), List.of());

        s.updateScene(updated, "{\"n\":2}");

        assertThat(s.scene).isSameAs(updated);
        assertThat(s.scene.scene()).isEqualTo("t2");
        assertThat(s.canonicalScene).isEqualTo("{\"n\":2}");
    }

    /** 结构化模式：保留设备进度；删除设备清理状态；接口变更重置提示符但保留进度。 */
    @Test void updateSceneMergesDeviceStateByDeviceId() {
        var store = new SessionStore();
        var scene = new SceneRequest("t", "", List.of(
            new GatewayTypes.DeviceSpec("SW1", "S5700", "SWITCH", List.of("GigabitEthernet0/0/1"), "", "", "",
                null, null, null, List.of(), List.of()),
            new GatewayTypes.DeviceSpec("RT1", "AR1", "ROUTER", List.of("GigabitEthernet0/0/0"), "", "", "",
                null, null, null, List.of(), List.of()),
            new GatewayTypes.DeviceSpec("PC1", "PC-1", "PC", List.of("Ethernet0"), "", "", "",
                null, null, null, List.of(), List.of())), List.of());
        var s = store.create(scene, "{}");
        s.lastPrompt.put("SW1", "[SW1-GigabitEthernet0/0/1]");
        s.lastPrompt.put("RT1", "[RT1]");
        s.lastPrompt.put("PC1", "C:\\>");
        s.putOrderState("SW1", new SessionStore.OrderState(Set.of("a"), 3));
        s.putOrderState("RT1", new SessionStore.OrderState(Set.of("b"), 2));
        s.putOrderState("PC1", new SessionStore.OrderState(Set.of("c"), 1));
        s.putDeviceState("SW1", new GatewayTypes.DeviceState("if:Vlanif10", List.of()));
        s.putDeviceState("RT1", new GatewayTypes.DeviceState("system", List.of()));
        s.putDeviceState("PC1", new GatewayTypes.DeviceState("person", List.of()));

        // 删除 PC1；SW1 接口清单变化；RT1 原样保留；新增 R1。
        var updated = new SceneRequest("t", "", List.of(
            new GatewayTypes.DeviceSpec("SW1", "S5700", "SWITCH",
                List.of("GigabitEthernet0/0/1", "GigabitEthernet0/0/2"), "", "", "",
                null, null, null, List.of(), List.of()),
            new GatewayTypes.DeviceSpec("RT1", "AR1", "ROUTER", List.of("GigabitEthernet0/0/0"), "", "", "",
                null, null, null, List.of(), List.of()),
            new GatewayTypes.DeviceSpec("R1", "AR1", "ROUTER", List.of("GigabitEthernet0/0/1"), "", "", "",
                null, null, null, List.of(), List.of())), List.of());
        s.updateScene(updated, "{\"n\":2}");

        assertThat(s.lastPrompt).doesNotContainKey("PC1");                          // 删除设备清理提示符
        assertThat(s.orderState("PC1").completedActions()).isEmpty();                // 删除设备清理进度
        assertThat(s.deviceState("PC1")).isNull();                                   // 删除设备清理运行期状态
        assertThat(s.lastPrompt).doesNotContainKey("SW1");                           // 改接口 → 提示符重置
        assertThat(s.orderState("SW1").completedActions()).containsExactly("a");     // 改接口 → 进度保留
        assertThat(s.orderState("SW1").revision()).isEqualTo(3L);
        assertThat(s.deviceState("SW1")).isNull();                                   // 改接口 → 视图/三层状态重置
        assertThat(s.lastPrompt).containsEntry("RT1", "[RT1]");                      // 未变更设备状态原样保留
        assertThat(s.orderState("RT1").revision()).isEqualTo(2L);
        assertThat(s.deviceState("RT1")).isNotNull();                                // 未变更设备状态原样保留
        assertThat(s.orderState("R1")).isEqualTo(SessionStore.OrderState.START);     // 新增设备从零开始
    }

    /** 删除最后一台设备后重摆同 ID：不得继承提示符、进度与摘要事实。 */
    @Test void deletingAllDevicesClearsStateSoReAddStartsFresh() {
        var store = new SessionStore();
        var device = new GatewayTypes.DeviceSpec("S2", "S5700", "SWITCH", List.of("GigabitEthernet0/0/1"), "", "", "",
            null, null, null, List.of(), List.of());
        var s = store.create(new SceneRequest("t", "", List.of(device), List.of()), "{}");
        s.lastPrompt.put("S2", "[S2]");
        s.putOrderState("S2", new SessionStore.OrderState(Set.of("a"), 2));
        s.summaryJson = new ContextSummary(1, "g", java.util.Map.of("S2", List.of("VLAN 10")),
            List.of(), List.of(), "", 1, 1L).toJson(new ObjectMapper());

        s.updateScene(new SceneRequest("t", "", List.of(), List.of()), "{}");

        assertThat(s.lastPrompt).doesNotContainKey("S2");
        assertThat(s.orderState("S2").completedActions()).isEmpty();
        assertThat(s.summaryJson).doesNotContain("VLAN 10");

        s.updateScene(new SceneRequest("t", "", List.of(device), List.of()), "{}");

        assertThat(s.lastPrompt).doesNotContainKey("S2");
        assertThat(s.orderState("S2").completedActions()).isEmpty();
        assertThat(s.summaryJson).doesNotContain("VLAN 10");
    }

    /** 自由描述模式没有设备 id 依据，更新场景不得清理已有设备状态。 */
    @Test void updateSceneInFreeModeKeepsDeviceState() {        var store = new SessionStore();
        var s = store.create(new SceneRequest("自由描述", "", List.of(), List.of()), "{}");
        s.lastPrompt.put("S1", "<S1>");
        s.putOrderState("S1", new SessionStore.OrderState(Set.of("x"), 2));

        s.updateScene(new SceneRequest("自由描述2", "", List.of(), List.of()), "{}");

        assertThat(s.lastPrompt).containsEntry("S1", "<S1>");
        assertThat(s.orderState("S1").revision()).isEqualTo(2L);
    }

    @Test void getRefreshesTouchAndEvictIdleRemovesStale() {
        var store = new SessionStore();
        var fresh = store.create(SCENE, "{}");
        var stale = store.create(SCENE, "{}");
        stale.lastTouch = System.currentTimeMillis() - SessionStore.IDLE_MILLIS - 1000;

        store.get(fresh.id);   // 触碰刷新 lastTouch
        store.evictIdle();

        assertThat(store.get(fresh.id)).isNotNull();
        assertThat(store.get(stale.id)).isNull();
    }

    @Test void deleteRemovesSession() {
        var store = new SessionStore();
        var s = store.create(SCENE, "{}");
        assertThat(store.delete(s.id)).isTrue();
        assertThat(store.get(s.id)).isNull();
        assertThat(store.delete(s.id)).isFalse();
    }

    @Test void restoresSessionStateFromDbSnapshot(@TempDir Path dir) {
        var file = dir.resolve("session-store.db");
        var mapper = new ObjectMapper();
        var p1 = new SessionPersistence(mapper, true, file.toString());
        var first = new SessionStore(p1);
        var s = first.create(SCENE, "{}");
        s.history.add(new ChatMessage("user", "system-view"));
        s.history.add(new ChatMessage("assistant", "<Huawei>"));
        s.lastPrompt.put("SW1", "<Huawei>");
        s.putOrderState("SW1", new SessionStore.OrderState(Set.of("system-view"), 1));
        first.save(s);
        p1.close();

        var p2 = new SessionPersistence(mapper, true, file.toString());
        var second = new SessionStore(p2);
        var restored = second.get(s.id);
        assertThat(restored).isNotNull();
        assertThat(restored.history).extracting(ChatMessage::content).containsExactly("system-view", "<Huawei>");
        assertThat(restored.lastPrompt).containsEntry("SW1", "<Huawei>");
        assertThat(restored.orderState("SW1").completedActions()).containsExactly("system-view");
        assertThat(restored.orderState("SW1").revision()).isEqualTo(1L);
        p2.close();
    }

    /** 三层视图与 layer3 必须随会话持久化，重启后第一条命令仍能基于原状态判定。 */
    @Test void restoresDeviceStateFromDbSnapshot(@TempDir Path dir) {
        var file = dir.resolve("session-store.db");
        var mapper = new ObjectMapper();
        var p1 = new SessionPersistence(mapper, true, file.toString());
        var first = new SessionStore(p1);
        var s = first.create(SCENE, "{}");
        s.putDeviceState("SW1", new GatewayTypes.DeviceState("if:Vlanif10",
            List.of(new GatewayTypes.Layer3State("Vlanif10", "192.168.1.14", "255.255.255.240", true))));
        first.save(s);
        p1.close();

        var p2 = new SessionPersistence(mapper, true, file.toString());
        var second = new SessionStore(p2);
        var restored = second.get(s.id);
        assertThat(restored).isNotNull();
        var state = restored.deviceState("SW1");
        assertThat(state).isNotNull();
        assertThat(state.view()).isEqualTo("if:Vlanif10");
        assertThat(state.layer3()).extracting(GatewayTypes.Layer3State::ip).containsExactly("192.168.1.14");
        p2.close();
    }

    @Test void deletedSessionIsNotRestored(@TempDir Path dir) {
        var file = dir.resolve("session-store.db");
        var mapper = new ObjectMapper();
        var p1 = new SessionPersistence(mapper, true, file.toString());
        var first = new SessionStore(p1);
        var s = first.create(SCENE, "{}");
        assertThat(first.delete(s.id)).isTrue();
        p1.close();

        var p2 = new SessionPersistence(mapper, true, file.toString());
        var second = new SessionStore(p2);
        assertThat(second.get(s.id)).isNull();
        p2.close();
    }

    /** 关卡切换视为新实验：清空摘要与压缩游标，让历史重新参与上下文。 */
    @Test void levelChangeClearsSummary() {
        var store = new SessionStore();
        var s = store.create(new SceneRequest("t", "", List.of(), List.of()), "{}");
        s.summaryJson = "{\"version\":1}";
        s.compressedUpTo = 4;
        s.summaryUpdatedAt = 1L;
        s.putDeviceState("SW1", new GatewayTypes.DeviceState("system", List.of()));

        s.updateScene(new SceneRequest("t2", "p03-l01", List.of(), List.of()), "{}");

        assertThat(s.summaryJson).isNull();
        assertThat(s.compressedUpTo).isZero();
        assertThat(s.summaryUpdatedAt).isZero();
        assertThat(s.deviceState("SW1")).isNull();   // 关卡切换清理上一关的视图/三层状态
    }

    @Test void restoresSummaryStateFromDbSnapshot(@TempDir Path dir) {
        var file = dir.resolve("session-store.db");
        var mapper = new ObjectMapper();
        var p1 = new SessionPersistence(mapper, true, file.toString());
        var first = new SessionStore(p1);
        var s = first.create(SCENE, "{}");
        s.history.add(new ChatMessage("user", "sysname R1"));
        s.history.add(new ChatMessage("assistant", "[R1]"));
        s.summaryJson = "{\"version\":1,\"devices\":{\"R1\":[\"sysname R1\"]}}";
        s.compressedUpTo = 2;
        s.summaryUpdatedAt = 123L;
        first.save(s);
        p1.close();

        var p2 = new SessionPersistence(mapper, true, file.toString());
        var second = new SessionStore(p2);
        var restored = second.get(s.id);
        assertThat(restored).isNotNull();
        assertThat(restored.summaryJson).contains("sysname R1");
        assertThat(restored.compressedUpTo).isEqualTo(2);
        assertThat(restored.summaryUpdatedAt).isEqualTo(123L);
        p2.close();
    }

    @Test void clampsOutOfRangeCompressedUpToOnRestore(@TempDir Path dir) {
        var file = dir.resolve("session-store.db");
        var mapper = new ObjectMapper();
        var p1 = new SessionPersistence(mapper, true, file.toString());
        var first = new SessionStore(p1);
        var s = first.create(SCENE, "{}");
        s.history.add(new ChatMessage("user", "a"));
        s.history.add(new ChatMessage("assistant", "b"));
        s.summaryJson = "{\"version\":1}";
        s.compressedUpTo = 99;                                  // 越界游标
        first.save(s);
        p1.close();

        var p2 = new SessionPersistence(mapper, true, file.toString());
        var second = new SessionStore(p2);
        var restored = second.get(s.id);
        assertThat(restored.compressedUpTo).isEqualTo(2);       // 夹紧到 history.size()
        p2.close();
    }
}
