package com.hmlab.ensp.gateway;

import com.hmlab.ensp.gateway.GatewayTypes.ChatMessage;
import com.hmlab.ensp.gateway.GatewayTypes.SceneRequest;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.assertj.core.api.Assertions.*;

/** 会话存储测试：历史封顶压缩保留锚点与最近交互，空闲会话被定时回收。 */
class SessionStoreTest {
    private static final SceneRequest SCENE = new SceneRequest("t", "", List.of(), List.of());

    @Test void compressKeepsAnchorAndRecentAndStaysUnderCap() {
        var store = new SessionStore();
        var s = store.create(SCENE, "{}");
        s.history.add(new ChatMessage("user", "场景交代"));
        s.history.add(new ChatMessage("assistant", "已记住"));
        for (int i = 0; i < 300; i++) s.history.add(new ChatMessage(i % 2 == 0 ? "user" : "assistant", "m" + i));

        SessionStore.compress(s);

        assertThat(s.history).hasSizeLessThanOrEqualTo(SessionStore.KEEP_RECENT + 4);
        assertThat(s.history.get(0).content()).isEqualTo("场景交代");        // 锚点保留
        assertThat(s.history.get(1).content()).isEqualTo("已记住");
        assertThat(s.history).anyMatch(m -> m.content().startsWith("[系统压缩]")); // 中段折叠为摘要
        assertThat(s.history.getLast().content()).isEqualTo("m299");          // 最近交互保留
    }

    @Test void compressIsNoOpUnderCap() {
        var s = new SessionStore().create(SCENE, "{}");
        for (int i = 0; i < SessionStore.MAX_MESSAGES; i++) s.history.add(new ChatMessage("user", "m" + i));
        int before = s.history.size();
        SessionStore.compress(s);
        assertThat(s.history).hasSize(before);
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
}
