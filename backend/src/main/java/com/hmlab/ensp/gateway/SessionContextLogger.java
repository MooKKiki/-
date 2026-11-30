package com.hmlab.ensp.gateway;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hmlab.ensp.gateway.GatewayTypes.ChatMessage;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.io.BufferedWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 会话上下文 JSONL 记录器：每轮对话（含场景初始化）调用模型后，把当轮实际送入模型的
 * 完整上下文（system + history + 本轮 user）以一行 JSON 追加写入日志文件，便于复盘与调试。
 * 文件路径相对后端进程工作目录（通常为 backend/），关闭开关默认开启；写入失败只记警告不影响主流程。
 */
@Component
public class SessionContextLogger {
    private static final Logger log = LoggerFactory.getLogger(SessionContextLogger.class);
    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS");

    private final boolean enabled;
    private final Path file;
    private final ObjectMapper mapper;
    private final Object writeLock = new Object();
    private BufferedWriter writer;

    public SessionContextLogger(ObjectMapper mapper,
                                @Value("${gateway.session-context.enabled:true}") boolean enabled,
                                @Value("${gateway.session-context.file:logs/session-context.jsonl}") String file) {
        this.mapper = mapper;
        this.enabled = enabled;
        this.file = Paths.get(file);
        if (!enabled) return;
        try {
            if (this.file.getParent() != null) Files.createDirectories(this.file.getParent());
            openWriter();
        } catch (Exception e) {
            log.warn("会话上下文记录器初始化失败，已禁用：{}", e.toString());
        }
    }

    /** 追加一轮上下文记录：event=turn（终端命令）/ scene（场景初始化），messages 为送入模型的完整列表。 */
    public void logContext(String sessionId, String event, String deviceId, String command, String verdict,
                           List<ChatMessage> messages) {
        if (!enabled || writer == null) return;
        Map<String, Object> entry = new LinkedHashMap<>();
        entry.put("ts", LocalDateTime.now().format(TS));
        entry.put("event", event);
        entry.put("sessionId", sessionId);
        if (deviceId != null) entry.put("deviceId", deviceId);
        if (command != null) entry.put("command", command);
        if (verdict != null) entry.put("verdict", verdict);
        entry.put("messageCount", messages.size());
        entry.put("messages", messages);
        String line;
        try { line = mapper.writeValueAsString(entry); }
        catch (Exception e) { return; }
        synchronized (writeLock) {
            try {
                writer.write(line);
                writer.write(System.lineSeparator());
                writer.flush();
            } catch (Exception e) {
                log.warn("会话上下文写入失败：{}", e.toString());
                closeQuietly();
            }
        }
    }

    private void openWriter() throws java.io.IOException {
        writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8,
            StandardOpenOption.CREATE, StandardOpenOption.APPEND);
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
