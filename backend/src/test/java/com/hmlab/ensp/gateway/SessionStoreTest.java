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

/** 会话存储测试：短期窗口裁剪只保留最近轮次，运行期可替换场景，空闲会话被定时回收。 */
class SessionStoreTest {
    private static final SceneRequest SCENE = new SceneRequest("t", "", List.of(), List.of());

    @Test void trimRecentKeepsOnlyLastTurnsAndDropsOld() {
        var store = new SessionStore();
        var s = store.create(SCENE, "{}");
        for (int i = 0; i < 300; i++) s.history.add(new ChatMessage(i % 2 == 0 ? "user" : "assistant", "m" + i));

        SessionStore.trimRecent(s);

        assertThat(s.history).hasSize(2 * SessionStore.RECENT_TURNS);        // 窗口封顶
        assertThat(s.history.getFirst().content())
            .isEqualTo("m" + (300 - 2 * SessionStore.RECENT_TURNS));         // 早期被丢弃
        assertThat(s.history.getLast().content()).isEqualTo("m299");         // 最近交互保留
    }

    @Test void trimRecentIsNoOpUnderCap() {
        var s = new SessionStore().create(SCENE, "{}");
        for (int i = 0; i < 2 * SessionStore.RECENT_TURNS; i++) s.history.add(new ChatMessage("user", "m" + i));
        int before = s.history.size();
        SessionStore.trimRecent(s);
        assertThat(s.history).hasSize(before);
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

    @Test void restoresSessionStateFromJsonlSnapshot(@TempDir Path dir) {
        var file = dir.resolve("session-store.jsonl");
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

    @Test void deletedSessionIsNotRestored(@TempDir Path dir) {
        var file = dir.resolve("session-store.jsonl");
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
}
