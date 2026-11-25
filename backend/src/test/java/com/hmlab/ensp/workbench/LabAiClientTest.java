package com.hmlab.ensp.workbench;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hmlab.ensp.simulation.AiProperties;
import com.hmlab.ensp.simulation.SimulationException;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import static com.hmlab.ensp.workbench.LabTypes.*;
import static org.assertj.core.api.Assertions.*;

class LabAiClientTest {
    @Test void modelGetsEvidenceAndCannotInventCitationsOrState()throws Exception{
        var mapper=new ObjectMapper();var request=new AtomicReference<String>();var content=new AtomicReference<String>("{\"explanation\":\"已进入系统视图\",\"citations\":[]}");
        var server=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
        server.createContext("/v1/chat/completions",exchange->{
            request.set(new String(exchange.getRequestBody().readAllBytes(),StandardCharsets.UTF_8));
            byte[] output=mapper.writeValueAsBytes(Map.of("choices",List.of(Map.of("finish_reason","stop","message",Map.of("content",content.get())))));
            exchange.sendResponseHeaders(200,output.length);exchange.getResponseBody().write(output);exchange.close();
        });server.start();
        try{
            var catalog=new KnowledgeCatalog(mapper);var client=new LabAiClient(new AiProperties("http://127.0.0.1:"+server.getAddress().getPort()+"/v1","test-model","test-key",5),mapper);
            var service=new LabService(catalog,new CommandEngine(),new SimpleHostEngine(),client);
            var event=new Event(UUID.randomUUID(),0,"p03-l01","R1","COMMAND","system-view",null,null,"实验背景");
            var result=service.submit(event);assertThat(result.snapshot().prompt()).isEqualTo("[HUAWEI]");
            var payload=mapper.readTree(mapper.readTree(request.get()).path("messages").get(1).path("content").asText());
            assertThat(payload.path("evidence").size()).isGreaterThan(0);assertThat(payload.path("state").path("view").asText()).isEqualTo("USER");
            content.set("{\"explanation\":\"改名\",\"citations\":[\"invented\"]}");
            assertThatThrownBy(()->service.submit(new Event(UUID.randomUUID(),1,"p03-l01","R1","COMMAND","sysname SW1",null,null,""))).isInstanceOf(SimulationException.class);
            assertThat(service.snapshot("p03-l01","R1").revision()).isEqualTo(1);
            assertThat(service.snapshot("p03-l01","R1").state().hostname()).isEqualTo("HUAWEI");
        }finally{server.stop(0);}
    }
}
