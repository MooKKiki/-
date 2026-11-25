package com.hmlab.ensp.workbench;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import java.util.UUID;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties={"simulation.ai.base-url=","simulation.ai.model=","simulation.ai.api-key="})
@AutoConfigureMockMvc
class LabApiTest {
    @Autowired MockMvc mvc;
    @Test void completionDoesNotExecuteAndInvalidInputWorksWithoutAi()throws Exception{
        mvc.perform(get("/api/lab/catalog")).andExpect(status().isOk()).andExpect(jsonPath("$.levels.length()").value(18));
        mvc.perform(get("/api/lab/completion").param("levelId","p03-l01").param("deviceId","R1").param("revision","0").param("line","sys")).andExpect(status().isOk()).andExpect(jsonPath("$.line").value("system-view "));
        mvc.perform(post("/api/lab/events").contentType("application/json").content(event("syy"))).andExpect(status().isOk()).andExpect(jsonPath("$.accepted").value(false)).andExpect(jsonPath("$.snapshot.revision").value(0));
        mvc.perform(post("/api/lab/events").contentType("application/json").content(event("system-view"))).andExpect(status().isServiceUnavailable()).andExpect(jsonPath("$.code").value("AI_NOT_CONFIGURED"));
        mvc.perform(get("/api/lab").param("levelId","p03-l01").param("deviceId","R1")).andExpect(status().isOk()).andExpect(jsonPath("$.prompt").value("<HUAWEI>"));
        mvc.perform(get("/api/lab").param("levelId","missing").param("deviceId","R1")).andExpect(status().isBadRequest());
    }
    String event(String command){return "{\"requestId\":\""+UUID.randomUUID()+"\",\"expectedRevision\":0,\"levelId\":\"p03-l01\",\"deviceId\":\"R1\",\"type\":\"COMMAND\",\"command\":\""+command+"\"}";}
    @Test void interfaceJsonRoundTripWorksWithoutAiAndRejectsInvalidIp() throws Exception {
        String body = """
            {"requestId":"%s","expectedRevision":%d,"levelId":"p03-l01","deviceId":"R3",
             "type":"INTERFACE_ADD","portId":"Vlanif80","interfaceConfig":
             {"ipAddress":"%s","mask":"24","adminUp":true,"mode":"HYBRID","vlan":1}}
            """;
        mvc.perform(post("/api/lab/events").contentType("application/json").content(body.formatted(UUID.randomUUID(),0,"999.1.1.1")))
            .andExpect(status().isBadRequest());
        mvc.perform(get("/api/lab").param("levelId","p03-l01").param("deviceId","R3"))
            .andExpect(jsonPath("$.revision").value(0));
        mvc.perform(post("/api/lab/events").contentType("application/json").content(body.formatted(UUID.randomUUID(),0,"10.80.0.1")))
            .andExpect(status().isOk()).andExpect(jsonPath("$.accepted").value(true))
            .andExpect(jsonPath("$.snapshot.revision").value(1))
            .andExpect(jsonPath("$.snapshot.state.ports[?(@.id == 'Vlanif80')].ipAddress").value("10.80.0.1"));
    }
}
