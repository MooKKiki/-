package com.hmlab.ensp.simulation;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties={"simulation.ai.base-url=", "simulation.ai.model=", "simulation.ai.api-key="})
@AutoConfigureMockMvc
class SimulationApiTest {
    @Autowired MockMvc mvc;
    @Test void initialScenarioIsAvailableWithoutAnyRealDevice() throws Exception {
        mvc.perform(get("/api/simulation")).andExpect(status().isOk())
            .andExpect(jsonPath("configured").value(false))
            .andExpect(jsonPath("state.ports.length()").value(4))
            .andExpect(jsonPath("state.poweredOn").value(true))
            .andExpect(jsonPath("apiKey").doesNotExist());
    }
    @Test void missingModelConfigurationIsActionableAndDoesNotMutateState() throws Exception {
        mvc.perform(post("/api/simulation/events").contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"requestId":"0a6e7ccb-a8a1-4814-91a5-a0be6a10a81e","expectedRevision":0,"type":"COMMAND","command":"system-view"}
                """))
            .andExpect(status().isServiceUnavailable()).andExpect(jsonPath("code").value("AI_NOT_CONFIGURED"));
        mvc.perform(get("/api/simulation")).andExpect(jsonPath("revision").value(0));
    }
    @Test void invalidPhysicalActionIsRejectedBeforeCallingModel() throws Exception {
        mvc.perform(post("/api/simulation/events").contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"requestId":"01f04122-306e-4425-bec4-765e65efa730","expectedRevision":0,"type":"CABLE","portId":"not-a-port","enabled":true}
                """))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("code").value("INVALID_EVENT"));
    }
}
