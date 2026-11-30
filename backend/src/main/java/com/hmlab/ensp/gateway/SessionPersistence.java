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
import java.io.BufferedWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/**
 * 会话状态持久化：把每个会话的完整快照（场景、短期历史、提示符、顺序状态）以一行 JSON 追加写入 jsonl，
 * 后端重启后按 sessionId 取最后一条未删除快照恢复。启动时重写文件压缩历史行；写入失败只告警，不影响主流程。
 * 文件路径相对后端进程工作目录（通常为 backend/）。
 */
@Component
public class SessionPersistence {
    private static final Logger log = LoggerFactory.getLogger(SessionPersistence.class);

    /** 一条完整会话快照；deleted=true 为删除墓碑，重启恢复时据此剔除会话。 */
    public record Snapshot(String sessionId, SceneRequest scene, String canonicalScene,
                           List<ChatMessage> history, Map<String, String> lastPrompt,
                           Map<String, OrderState> order, long lastTouch, boolean deleted) {}

    private final boolean enabled;
    private final Path file;
    private final ObjectMapper mapper;
    private final Object writeLock = new Object();
    private BufferedWriter writer;
    /** 最近一次读取是否出现过失败：出现时禁止重写，避免把读不出来的行当垃圾清掉。 */
    private boolean readFailed;

    public SessionPersistence(ObjectMapper mapper,
                              @Value("${gateway.session-persistence.enabled:true}") boolean enabled,
                              @Value("${gateway.session-persistence.file:logs/session-store.jsonl}") String file) {
        this.mapper = mapper;
        this.enabled = enabled;
        this.file = Paths.get(file);
        if (enabled) openWriter();
    }

    /** 读取全部快照：同一 sessionId 以最后一条为准，删除墓碑剔除会话（顺序保持首次出现顺序）。 */
    public List<Snapshot> load() {
        readFailed = false;
        if (!enabled) return List.of();
        Map<String, Snapshot> live = new LinkedHashMap<>();
        if (!Files.exists(file)) return List.of();
        try {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                if (line.isBlank()) continue;
                try {
                    Snapshot snap = mapper.readValue(line, Snapshot.class);
                    if (snap.sessionId() == null) continue;
                    if (snap.deleted()) live.remove(snap.sessionId());
                    else live.put(snap.sessionId(), snap);
                } catch (Exception e) {
                    readFailed = true;
                    log.warn("会话快照行解析失败，已跳过：{}", e.toString());
                }
            }
        } catch (Exception e) {
            readFailed = true;
            log.warn("会话快照文件读取失败，保留原文件：{}", e.toString());
            return List.of();
        }
        return List.copyOf(live.values());
    }

    /** 追加一条会话快照（全量覆盖该会话的上一版状态）。 */
    public void append(Snapshot snapshot) {
        if (!enabled || writer == null) return;
        String line;
        try { line = mapper.writeValueAsString(snapshot); }
        catch (Exception e) { return; }
        synchronized (writeLock) {
            try {
                writer.write(line);
                writer.write(System.lineSeparator());
                writer.flush();
            } catch (Exception e) {
                log.warn("会话快照写入失败：{}", e.toString());
                closeQuietly();
            }
        }
    }

    /** 用给定快照重写文件（启动恢复后压缩：墓碑与过期会话不再保留）；先写临时文件再替换，避免中途失败损坏原文件。 */
    public void rewrite(Collection<Snapshot> snapshots) {
        if (!enabled || readFailed) return;
        synchronized (writeLock) {
            closeQuietly();
            Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
            try {
                if (file.getParent() != null) Files.createDirectories(file.getParent());
                try (BufferedWriter w = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8,
                        StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
                    for (Snapshot snap : snapshots) {
                        w.write(mapper.writeValueAsString(snap));
                        w.write(System.lineSeparator());
                    }
                }
                try { Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE); }
                catch (Exception atomicFailed) { Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING); }
            } catch (Exception e) {
                log.warn("会话快照压缩失败，沿用原文件：{}", e.toString());
            }
            openWriter();
        }
    }

    private void openWriter() {
        try {
            if (file.getParent() != null) Files.createDirectories(file.getParent());
            writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (Exception e) {
            log.warn("会话持久化初始化失败，已禁用：{}", e.toString());
            writer = null;
        }
    }

    private void closeQuietly() {
        try { if (writer != null) writer.close(); } catch (Exception ignore) { }
        writer = null;
    }

    @PreDestroy
    public void close() {
        synchronized (writeLock) { closeQuietly(); }
    }
}
