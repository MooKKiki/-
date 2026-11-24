package com.hmlab.ensp.simulation;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import static com.hmlab.ensp.simulation.SimulationTypes.*;
import static org.assertj.core.api.Assertions.*;

class CompatibleAiClientTest {
    @Test void sendsAuthorizationContextAndParsesJsonFromCompatibleServer() throws Exception {
        var mapper = new ObjectMapper();
        var received = new AtomicReference<String>(); var auth = new AtomicReference<String>();
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
        server.createContext("/v1/chat/completions", exchange -> {
            received.set(new String(exchange.getRequestBody().readAllBytes(),StandardCharsets.UTF_8));
            auth.set(exchange.getRequestHeaders().getFirst("Authorization"));
            var analysis = new Analysis(false,"Error: Unrecognized command.","当前视图不可执行",initial());
            byte[] body = mapper.writeValueAsBytes(Map.of("choices",List.of(Map.of("finish_reason","stop","message",Map.of("content",mapper.writeValueAsString(analysis))))));
            exchange.sendResponseHeaders(200,body.length); exchange.getResponseBody().write(body); exchange.close();
        });
        server.start();
        try {
            var client = new CompatibleAiClient(new AiProperties("http://127.0.0.1:"+server.getAddress().getPort()+"/v1","test-model","test-key",5),mapper);
            var result = client.analyze(initial(),new Event(UUID.randomUUID(),0,Action.COMMAND,"sysname S1",null,null,"data"));
            assertThat(result.accepted()).isFalse(); assertThat(result.state()).isEqualTo(initial());
            assertThat(auth.get()).isEqualTo("Bearer test-key");
            var body = mapper.readTree(received.get());
            assertThat(body.path("response_format").path("type").asText()).isEqualTo("json_object");
            var payload = mapper.readTree(body.path("messages").get(1).path("content").asText());
            assertThat(payload.path("state").path("view").asText()).isEqualTo("USER");
            assertThat(payload.path("event").path("command").asText()).isEqualTo("sysname S1");
        } finally { server.stop(0); }
    }
    @Test void upstreamErrorDoesNotExposeRawBodyOrCredentials() throws Exception {
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
        server.createContext("/chat/completions", exchange -> {
            byte[] body = "sensitive-provider-diagnostic".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(401,body.length); exchange.getResponseBody().write(body); exchange.close();
        });
        server.start();
        try {
            var client = new CompatibleAiClient(new AiProperties("http://127.0.0.1:"+server.getAddress().getPort(),"model","secret",5),new ObjectMapper());
            assertThatThrownBy(() -> client.analyze(initial(),new Event(UUID.randomUUID(),0,Action.COMMAND,"display vlan",null,null,"")))
                .isInstanceOf(SimulationException.class).hasMessageContaining("认证失败").hasMessageNotContaining("sensitive-provider");
        } finally { server.stop(0); }
    }
}
