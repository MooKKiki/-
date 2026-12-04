package com.hmlab.ensp.gateway;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hmlab.ensp.gateway.GatewayTypes.ChatMessage;
import com.hmlab.ensp.gateway.GatewayTypes.SceneRequest;
import com.hmlab.ensp.gateway.SessionStore.OrderState;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.*;
import java.util.*;

/**
 * 会话状态持久化：把每个会话的完整快照（场景、短期历史、提示符、顺序状态）以一行 JSON 存入 SQLite 单文件数据库，
 * 每个会话以 sessionId 为主键仅保留一行，删除会话即删行；后端重启后按 sessionId 恢复。写入失败只告警，不影响主流程。
 * 数据库文件路径相对后端进程工作目录（通常为 backend/），外部无独立服务、无需额外部署。
 */
@Component
public class SessionPersistence {
    private static final Logger log = LoggerFactory.getLogger(SessionPersistence.class);

    /** 一条完整会话快照；deleted=true 表示删除该会话（落盘时直接删行）。
     * summaryJson/compressedUpTo/summaryUpdatedAt 为上下文压缩状态，state 为每设备运行期状态；
     * 旧 payload 缺失这些字段时读为 null/0，天然兼容。 */
    public record Snapshot(String sessionId, SceneRequest scene, String canonicalScene,
                           List<ChatMessage> history, Map<String, String> lastPrompt,
                           Map<String, OrderState> order, long lastTouch, boolean deleted,
                           String summaryJson, int compressedUpTo, long summaryUpdatedAt,
                           Map<String, GatewayTypes.DeviceState> state) {

        public Snapshot {
            state = state == null ? Map.of() : state;
        }

        /** 兼容旧调用：无摘要状态。 */
        public Snapshot(String sessionId, SceneRequest scene, String canonicalScene,
                        List<ChatMessage> history, Map<String, String> lastPrompt,
                        Map<String, OrderState> order, long lastTouch, boolean deleted) {
            this(sessionId, scene, canonicalScene, history, lastPrompt, order, lastTouch, deleted, null, 0, 0L, Map.of());
        }
    }

    private final boolean enabled;
    private final Path file;
    private final String jdbcUrl;
    private final ObjectMapper mapper;
    private final Object lock = new Object();
    /** 初始化失败后禁用持久化（写为空操作、读返回空），不影响主流程。 */
    private volatile boolean available = true;
    /** 最近一次读取是否整体失败：失败时禁止重写，避免把读不出来的会话当垃圾清掉。 */
    private volatile boolean readFailed;

    public SessionPersistence(ObjectMapper mapper,
                              @Value("${gateway.session-persistence.enabled:true}") boolean enabled,
                              @Value("${gateway.session-persistence.file:logs/session-store.db}") String file) {
        this.mapper = mapper;
        this.enabled = enabled;
        this.file = Paths.get(file);
        this.jdbcUrl = "jdbc:sqlite:" + this.file.toAbsolutePath();
        if (enabled) initSchema();
    }

    /** 建库建表：文件不存在时 SQLite 自动创建，表结构幂等。 */
    private void initSchema() {
        try {
            Path parent = file.toAbsolutePath().getParent();
            if (parent != null) Files.createDirectories(parent);
            try (Connection c = open(); Statement s = c.createStatement()) {
                s.execute("""
                    CREATE TABLE IF NOT EXISTS session_snapshot (
                      session_id TEXT PRIMARY KEY,
                      payload    TEXT NOT NULL,
                      last_touch INTEGER NOT NULL
                    )""");
            }
        } catch (Exception e) {
            available = false;
            log.warn("会话持久化初始化失败，已禁用：{}", e.toString());
        }
    }

    /** 读取全部会话快照（每个 sessionId 仅一行，按首次写入顺序）。 */
    public List<Snapshot> load() {
        readFailed = false;
        if (!enabled || !available) return List.of();
        List<Snapshot> result = new ArrayList<>();
        synchronized (lock) {
            try (Connection c = open();
                 PreparedStatement ps = c.prepareStatement("SELECT payload FROM session_snapshot ORDER BY rowid");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    try {
                        Snapshot snap = mapper.readValue(rs.getString(1), Snapshot.class);
                        if (snap.sessionId() != null) result.add(snap);
                    } catch (Exception e) {
                        log.warn("会话快照行解析失败，已跳过：{}", e.toString());
                    }
                }
            } catch (Exception e) {
                readFailed = true;
                log.warn("会话快照读取失败，返回空：{}", e.toString());
                return List.of();
            }
        }
        return List.copyOf(result);
    }

    /** 写入一条会话快照：deleted=true 删除该行，否则以 sessionId 为主键覆盖（upsert）。 */
    public void append(Snapshot snapshot) {
        if (!enabled || !available || snapshot.sessionId() == null) return;
        String payload;
        try { payload = mapper.writeValueAsString(snapshot); }
        catch (Exception e) { return; }
        synchronized (lock) {
            try (Connection c = open()) {
                if (snapshot.deleted()) {
                    try (PreparedStatement ps = c.prepareStatement(
                            "DELETE FROM session_snapshot WHERE session_id = ?")) {
                        ps.setString(1, snapshot.sessionId());
                        ps.executeUpdate();
                    }
                } else {
                    try (PreparedStatement ps = c.prepareStatement("""
                            INSERT INTO session_snapshot(session_id, payload, last_touch)
                            VALUES (?, ?, ?)
                            ON CONFLICT(session_id) DO UPDATE SET
                              payload = excluded.payload,
                              last_touch = excluded.last_touch
                            """)) {
                        ps.setString(1, snapshot.sessionId());
                        ps.setString(2, payload);
                        ps.setLong(3, snapshot.lastTouch());
                        ps.executeUpdate();
                    }
                }
            } catch (Exception e) {
                log.warn("会话快照写入失败：{}", e.toString());
            }
        }
    }

    /** 用给定快照集合整理库表：删除不在集合中的过期/已删会话；读取整体失败时跳过以免误删。 */
    public void rewrite(Collection<Snapshot> snapshots) {
        if (!enabled || !available || readFailed) return;
        List<String> keep = new ArrayList<>();
        for (Snapshot s : snapshots) if (s.sessionId() != null) keep.add(s.sessionId());
        synchronized (lock) {
            try (Connection c = open()) {
                if (keep.isEmpty()) {
                    try (Statement st = c.createStatement()) {
                        st.executeUpdate("DELETE FROM session_snapshot");
                    }
                    return;
                }
                String placeholders = String.join(",", Collections.nCopies(keep.size(), "?"));
                try (PreparedStatement ps = c.prepareStatement(
                        "DELETE FROM session_snapshot WHERE session_id NOT IN (" + placeholders + ")")) {
                    for (int i = 0; i < keep.size(); i++) ps.setString(i + 1, keep.get(i));
                    ps.executeUpdate();
                }
            } catch (Exception e) {
                log.warn("会话快照清理失败：{}", e.toString());
            }
        }
    }

    /** 获取连接：SQLite 单文件、无需连接池；busy_timeout 避免并发写锁冲突时立即报错。 */
    private Connection open() throws SQLException {
        Connection c = DriverManager.getConnection(jdbcUrl);
        try (Statement s = c.createStatement()) {
            s.execute("PRAGMA busy_timeout=5000");
        }
        return c;
    }

    /** 无长连接需要释放，保留生命周期方法以兼容容器关闭流程。 */
    @PreDestroy
    public void close() { }
}
