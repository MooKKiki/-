package com.hmlab.ensp.config;

import com.hmlab.ensp.web.TerminalWebSocketHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketConfiguration implements WebSocketConfigurer {
    private final TerminalWebSocketHandler handler;
    public WebSocketConfiguration(TerminalWebSocketHandler handler) { this.handler = handler; }
    @Override public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        // Spring's default same-origin check remains enabled; Vite preserves the browser host.
        registry.addHandler(handler, "/ws/device");
    }
}
