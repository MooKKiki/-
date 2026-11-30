package com.hmlab.ensp.gateway;

import com.hmlab.ensp.gateway.GatewayTypes.ChatMessage;
import com.hmlab.ensp.gateway.GatewayTypes.SceneRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

/**
 * gateway 会话存储：内存态，按 sessionId 隔离。承载机房场景、多轮对话历史与每设备最新提示符。
 * 提供历史封顶压缩与空闲回收；MVP 不做持久化，进程重启即失效。
 */
@Component
public class SessionStore {
    /** 单会话历史消息封顶（system 之外），超出后压缩为摘要 + 最近若干轮。 */
    static final int MAX_MESSAGES = 120;
    /** 压缩时保留的最近消息条数。 */
    static final int KEEP_RECENT = 40;
    /** 空闲超过该时长的会话被回收。 */
    static final long IDLE_MILLIS = 2 * 60 * 60 * 1000L;

    /** 单设备确定性顺序门禁状态：已完成原子动作集合与会话修订号（拒绝不推进）。 */
    public record OrderState(Set<String> completedActions, long revision) {
        public static final OrderState START = new OrderState(Set.of(), 0L);
    }

    /** 单个仿真会话：场景快照 + 对话历史 + 每设备提示符 + 每设备顺序状态 + 会话锁 + 最近活跃时间。 */
    public static final class LabSession {
        public final UUID id;
        public final SceneRequest scene;
        public final String canonicalScene;
        public final List<ChatMessage> history = new ArrayList<>();
        public final Map<String, String> lastPrompt = new ConcurrentHashMap<>();
        public final Map<String, OrderState> order = new ConcurrentHashMap<>();
        public final ReentrantLock lock = new ReentrantLock();
        public volatile long lastTouch = System.currentTimeMillis();

        LabSession(UUID id, SceneRequest scene, String canonicalScene) {
            this.id = id; this.scene = scene; this.canonicalScene = canonicalScene;
        }
        public OrderState orderState(String deviceId) {
            return order.getOrDefault(deviceId.toLowerCase(Locale.ROOT), OrderState.START);
        }
        public void putOrderState(String deviceId, OrderState state) {
            order.put(deviceId.toLowerCase(Locale.ROOT), state);
        }
    }

    private final Map<UUID, LabSession> sessions = new ConcurrentHashMap<>();

    public LabSession create(SceneRequest scene, String canonicalScene) {
        var session = new LabSession(UUID.randomUUID(), scene, canonicalScene);
        sessions.put(session.id, session);
        return session;
    }

    public LabSession get(UUID id) {
        var s = sessions.get(id);
        if (s != null) s.lastTouch = System.currentTimeMillis();
        return s;
    }

    public boolean delete(UUID id) { return sessions.remove(id) != null; }

    public int size() { return sessions.size(); }

    /** 历史封顶压缩：保留首条场景 user 消息与 assistant 复述作为记忆锚点，中段折叠为摘要，保留最近 KEEP_RECENT 条。 */
    public static void compress(LabSession session) {
        synchronized (session.history) {
            if (session.history.size() <= MAX_MESSAGES) return;
            var trimmed = new ArrayList<ChatMessage>();
            // 锚点：最初的场景交代（前两条 user/assistant），保证模型始终记得拓扑来源。
            int anchor = Math.min(2, session.history.size());
            trimmed.addAll(session.history.subList(0, anchor));
            int dropped = session.history.size() - anchor - KEEP_RECENT;
            if (dropped > 0) {
                trimmed.add(new ChatMessage("user",
                    "[系统压缩] 之前 " + dropped + " 条命令与回显已折叠，配置结论请延续以下最近交互。"));
                trimmed.add(new ChatMessage("assistant", "好的，我会延续已建立的设备配置状态，仅据此后的最近交互继续。"));
            }
            trimmed.addAll(session.history.subList(session.history.size() - KEEP_RECENT, session.history.size()));
            session.history.clear();
            session.history.addAll(trimmed);
        }
    }

    /** 定时回收空闲会话；每 10 分钟扫描一次。 */
    @Scheduled(fixedDelay = 10 * 60 * 1000L)
    public void evictIdle() {
        long deadline = System.currentTimeMillis() - IDLE_MILLIS;
        sessions.entrySet().removeIf(e -> e.getValue().lastTouch < deadline);
    }
}
