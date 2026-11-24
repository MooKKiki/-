package com.hmlab.ensp;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.web.servlet.MockMvc;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class ApplicationContractTest {
    @Autowired MockMvc mvc;
    @LocalServerPort int port;

    @Test void exposesConfigurationWithoutClaimingDeviceConnectivity() throws Exception {
        mvc.perform(get("/api/device")).andExpect(status().isOk())
            .andExpect(jsonPath("id").value("switch-1"))
            .andExpect(jsonPath("terminal.available").value(false))
            .andExpect(jsonPath("monitor.available").value(false))
            .andExpect(jsonPath("password").doesNotExist());
    }

    @Test void unknownPortsAreNotInvented() throws Exception {
        mvc.perform(get("/api/device/ports")).andExpect(status().isOk())
            .andExpect(jsonPath("monitoring").value("NOT_CONFIGURED"))
            .andExpect(jsonPath("ports").isEmpty())
            .andExpect(jsonPath("observedAt").isEmpty());
    }

    @Test void missingAdapterReturnsApplicationErrorWithoutFakeDeviceOutput() throws Exception {
        var messages = new LinkedBlockingQueue<String>();
        var closed = new java.util.concurrent.CompletableFuture<Integer>();
        var listener = new WebSocket.Listener() {
            private final StringBuilder buffer = new StringBuilder();
            @Override public void onOpen(WebSocket socket) { socket.request(1); }
            @Override public CompletionStage<?> onText(WebSocket socket, CharSequence data, boolean last) {
                buffer.append(data);
                if (last) { messages.add(buffer.toString()); buffer.setLength(0); }
                socket.request(1);
                return null;
            }
            @Override public CompletionStage<?> onClose(WebSocket socket, int code, String reason) {
                closed.complete(code); return null;
            }
        };
        try (var client = HttpClient.newHttpClient()) {
            var socket = client.newWebSocketBuilder()
                .buildAsync(URI.create("ws://127.0.0.1:" + port + "/ws/device"), listener).get(5, TimeUnit.SECONDS);
            try {
                assertThat(messages.poll(5, TimeUnit.SECONDS)).contains("session.state", "DISCONNECTED");
                assertThat(messages.poll(5, TimeUnit.SECONDS)).contains("app.error", "ADAPTER_NOT_CONFIGURED");
                assertThat(closed.get(5, TimeUnit.SECONDS)).isEqualTo(1000);
                assertThat(messages).isEmpty();
            } finally { socket.abort(); }
        }
    }
}
