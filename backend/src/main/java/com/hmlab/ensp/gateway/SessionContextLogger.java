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

/**
 * 会话上下文 JSONL 记录器：按消息逐条追加，每行一条 {"role","content"}。
 * 首行是 system（每建立会话写入一次），之后用户输入追加 user 行、模型回复追加 assistant 行，
 * 整个文件按顺序读出来就是完整会话上下文。文件路径相对后端进程工作目录；写入失败只记警告。
 */
@Component
public class SessionContextLogger {
    private static final Logger log = LoggerFactory.getLogger(SessionContextLogger.class);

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

    /** 追加一条消息：一行一个 {"role","content"}，整个文件即连续上下文。 */
    public void logMessage(ChatMessage message) {
        if (!enabled || writer == null || message == null) return;
        String line;
        try { line = mapper.writeValueAsString(message); }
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
