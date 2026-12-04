package com.hmlab.ensp.gateway;

import com.hmlab.ensp.gateway.GatewayTypes.ChatMessage;
import com.hmlab.ensp.gateway.GatewayTypes.SceneRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

/**
 * gateway 会话存储：按 sessionId 隔离，承载机房场景、多轮对话历史与每设备最新提示符。
 * 内存为主，每次状态变更落盘一份 SQLite 快照（SessionPersistence），进程重启后自动恢复。
 */
@Component
public class SessionStore {
    private static final Logger log = LoggerFactory.getLogger(SessionStore.class);
    /** 空闲超过该时长的会话被回收。 */
    static final long IDLE_MILLIS = 2 * 60 * 60 * 1000L;

    /** 单设备确定性顺序门禁状态：已完成原子动作集合与会话修订号（拒绝不推进）。 */
    public record OrderState(Set<String> completedActions, long revision) {
        public static final OrderState START = new OrderState(Set.of(), 0L);
    }

    /** 单个仿真会话：场景快照 + 对话历史 + 每设备提示符 + 每设备顺序状态 + 会话锁 + 最近活跃时间。 */
    public static final class LabSession {
        public final UUID id;
        public volatile SceneRequest scene;
        public volatile String canonicalScene;
        /** 完整对话历史：累积每轮 user/assistant，拓扑由每轮快照另行承载；原文永久保留，压缩只影响送给模型的视图。 */
        public final List<ChatMessage> history = new ArrayList<>();
        /** 历史摘要 JSON；null 表示尚未压缩。 */
        public volatile String summaryJson;
        /** history 中已被摘要代表的截止下标（不含）。 */
        public volatile int compressedUpTo;
        /** 摘要更新时间，用于日志与排查。 */
        public volatile long summaryUpdatedAt;
        public final Map<String, String> lastPrompt = new ConcurrentHashMap<>();
        public final Map<String, OrderState> order = new ConcurrentHashMap<>();
        /** 每设备运行期状态（规范视图 + 三层配置），仅由确定性状态引擎在命令成功时更新。 */
        public final Map<String, GatewayTypes.DeviceState> deviceStates = new ConcurrentHashMap<>();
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
        public GatewayTypes.DeviceState deviceState(String deviceId) {
            return deviceStates.get(deviceId.toLowerCase(Locale.ROOT));
        }
        public void putDeviceState(String deviceId, GatewayTypes.DeviceState state) {
            deviceStates.put(deviceId.toLowerCase(Locale.ROOT), state);
        }
        /**
         * 运行期更新拓扑场景（设备增删/接线变更），下一次命令的快照即反映新场景。
         * 结构化模式下按设备 id 差集合并状态：删除的设备清理提示符与进度；
         * 保留设备进度不丢，但接口清单变化时提示符重置（等价于重新连接后回到用户视图）。
         * 自由描述模式无设备 id 可依据，状态整体保留。
         */
        public void updateScene(SceneRequest newScene, String canonical) {
            synchronized (history) {
                SceneRequest old = this.scene;
                this.scene = newScene;
                this.canonicalScene = canonical;
                // 关卡切换视为新实验：清空摘要、游标与设备运行期状态，避免沿用上一关的视图/三层配置。
                if (!Objects.equals(old == null ? null : old.levelId(), newScene == null ? null : newScene.levelId())) {
                    clearSummary();
                    deviceStates.clear();
                }
                if (newScene == null || newScene.devices() == null) return;
                var previous = new HashMap<String, GatewayTypes.DeviceSpec>();
                if (old != null && old.devices() != null)
                    for (var d : old.devices()) previous.put(safeLower(d.id()), d);
                var alive = new HashSet<String>();
                for (var d : newScene.devices()) {
                    if (d == null || d.id() == null) continue;
                    String key = safeLower(d.id());
                    alive.add(key);
                    var before = previous.get(key);
                    if (before != null && !sameInterfaces(before, d)) {
                        removePrompt(key);
                        dropSummaryDevice(d.id());
                        deviceStates.remove(key);
                    }
                }
                // 自由描述模式没有设备 id 可依据：新旧都为空时整体保留状态。
                if (previous.isEmpty() && alive.isEmpty()) return;
                // 删除的设备：清理摘要事实，避免重摆同一 ID 时继承旧配置。
                previous.forEach((key, device) -> {
                    if (!alive.contains(key)) dropSummaryDevice(device.id());
                });
                lastPrompt.keySet().removeIf(k -> !alive.contains(safeLower(k)));
                order.keySet().removeIf(k -> !alive.contains(safeLower(k)));
                deviceStates.keySet().removeIf(k -> !alive.contains(safeLower(k)));
            }
        }

        /** 清空摘要与游标（关卡切换时调用）。 */
        private void clearSummary() {
            summaryJson = null;
            compressedUpTo = 0;
            summaryUpdatedAt = 0;
        }

        /** 接口清单变化后，该设备的摘要事实可能已失效：从摘要 JSON 中移除该设备条目。 */
        private void dropSummaryDevice(String deviceId) {
            if (summaryJson != null && deviceId != null)
                summaryJson = ContextSummary.withoutDevice(summaryJson, deviceId);
        }

        /** 忽略大小写移除提示符（lastPrompt 以命令里的原始写法为键）。 */
        private void removePrompt(String deviceKey) {
            lastPrompt.keySet().removeIf(k -> safeLower(k).equals(deviceKey));
        }

        private static String safeLower(String s) {
            return s == null ? "" : s.toLowerCase(Locale.ROOT);
        }

        /** 接口清单是否一致（顺序无关）；改接口后原接口视图提示符已失效，需要重置。 */
        private static boolean sameInterfaces(GatewayTypes.DeviceSpec a, GatewayTypes.DeviceSpec b) {
            var left = a.interfaces() == null ? Set.<String>of() : new HashSet<>(a.interfaces());
            var right = b.interfaces() == null ? Set.<String>of() : new HashSet<>(b.interfaces());
            return left.equals(right);
        }
    }

    private final Map<UUID, LabSession> sessions = new ConcurrentHashMap<>();
    /** 状态快照落盘；为 null 表示纯内存（单元测试直接 new）。 */
    private final SessionPersistence persistence;

    /** 纯内存构造：测试用，不落盘。 */
    public SessionStore() {
        this.persistence = null;
    }

    @Autowired
    public SessionStore(SessionPersistence persistence) {
        this.persistence = persistence;
        restore(persistence.load());
    }

    /** 启动恢复：会话快照按 sessionId 唯一，已过空闲期的会话不再复活；恢复后清理过期/已删会话。 */
    private void restore(List<SessionPersistence.Snapshot> snapshots) {
        long deadline = System.currentTimeMillis() - IDLE_MILLIS;
        var kept = new ArrayList<SessionPersistence.Snapshot>();
        for (var snap : snapshots) {
            if (snap.lastTouch() < deadline) continue;
            UUID id;
            try { id = UUID.fromString(snap.sessionId()); } catch (Exception e) { continue; }
            var scene = snap.scene() == null ? new SceneRequest("", "", List.of(), List.of()) : snap.scene();
            var session = new LabSession(id, scene, snap.canonicalScene());
            if (snap.history() != null) synchronized (session.history) { session.history.addAll(snap.history()); }
            if (snap.lastPrompt() != null) session.lastPrompt.putAll(snap.lastPrompt());
            if (snap.order() != null) session.order.putAll(snap.order());
            if (snap.state() != null) session.deviceStates.putAll(snap.state());
            session.lastTouch = snap.lastTouch();
            // 恢复压缩状态：游标夹紧到 [0, history.size()]；摘要缺失但游标大于 0 时归零，避免丢历史。
            int upTo = snap.compressedUpTo();
            if (snap.summaryJson() == null || snap.summaryJson().isBlank()) upTo = 0;
            session.compressedUpTo = Math.max(0, Math.min(upTo, session.history.size()));
            session.summaryJson = session.compressedUpTo > 0 ? snap.summaryJson() : null;
            session.summaryUpdatedAt = snap.summaryUpdatedAt();
            sessions.put(id, session);
            kept.add(snap);
        }
        persistence.rewrite(kept);
        if (!kept.isEmpty()) log.info("从 SQLite 快照恢复会话 {} 个", kept.size());
    }

    /** 把会话当前完整状态落盘为快照；无持久化（测试）时为空操作。 */
    public void save(LabSession session) {
        if (persistence == null) return;
        List<ChatMessage> history;
        synchronized (session.history) { history = List.copyOf(session.history); }
        persistence.append(new SessionPersistence.Snapshot(session.id.toString(), session.scene,
            session.canonicalScene, history, Map.copyOf(session.lastPrompt), Map.copyOf(session.order),
            System.currentTimeMillis(), false, session.summaryJson, session.compressedUpTo,
            session.summaryUpdatedAt, Map.copyOf(session.deviceStates)));
    }

    private void saveDeleted(UUID id) {
        if (persistence == null) return;
        persistence.append(new SessionPersistence.Snapshot(id.toString(), null, null,
            List.of(), Map.of(), Map.of(), System.currentTimeMillis(), true));
    }

    public LabSession create(SceneRequest scene, String canonicalScene) {
        var session = new LabSession(UUID.randomUUID(), scene, canonicalScene);
        sessions.put(session.id, session);
        save(session);
        return session;
    }

    public LabSession get(UUID id) {
        var s = sessions.get(id);
        if (s != null) s.lastTouch = System.currentTimeMillis();
        return s;
    }

    public boolean delete(UUID id) {
        boolean removed = sessions.remove(id) != null;
        if (removed) saveDeleted(id);
        return removed;
    }

    public int size() { return sessions.size(); }

    /** 定时回收空闲会话；每 10 分钟扫描一次，被回收的会话同步写入删除快照。 */
    @Scheduled(fixedDelay = 10 * 60 * 1000L)
    public void evictIdle() {
        long deadline = System.currentTimeMillis() - IDLE_MILLIS;
        var expired = new ArrayList<UUID>();
        sessions.entrySet().removeIf(e -> {
            if (e.getValue().lastTouch >= deadline) return false;
            expired.add(e.getKey());
            return true;
        });
        for (UUID id : expired) saveDeleted(id);
    }
}
