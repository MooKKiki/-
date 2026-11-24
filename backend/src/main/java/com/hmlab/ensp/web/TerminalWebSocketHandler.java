package com.hmlab.ensp.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hmlab.ensp.session.DeviceSessionService;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import java.util.Map;

/** Negotiates the public event contract; real byte-stream forwarding is deliberately not simulated. */
@Component
public class TerminalWebSocketHandler extends TextWebSocketHandler {
    private final ObjectMapper mapper;
    private final DeviceSessionService sessions;
    public TerminalWebSocketHandler(ObjectMapper mapper, DeviceSessionService sessions) {
        this.mapper = mapper; this.sessions = sessions;
    }
    @Override public void afterConnectionEstablished(WebSocketSession socket) throws Exception {
        try {
            socket.sendMessage(new TextMessage(mapper.writeValueAsString(Map.of(
                "type", "session.state", "seq", 1, "connection", "DISCONNECTED",
                "view", "UNKNOWN", "phase", "UNKNOWN", "result", "UNKNOWN"))));
            socket.sendMessage(new TextMessage(mapper.writeValueAsString(Map.of(
                "type", "app.error", "seq", 2, "code", sessions.unavailableCode(),
                "message", sessions.unavailableMessage()))));
        } finally { socket.close(CloseStatus.NORMAL); }
    }
}
