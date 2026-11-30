package com.hmlab.ensp.gateway;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hmlab.ensp.gateway.GatewayTypes.ChatMessage;
import com.hmlab.ensp.simulation.CommandOrderValidator;
import com.hmlab.ensp.simulation.SimulationRetriever;
import com.hmlab.ensp.workbench.KnowledgeCatalog;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** gateway 接口层测试：注入假模型，验证场景初始化、命令解析（回显/提示符/判定）与错误码。 */
class GatewayControllerTest {
    private GatewayService service(Function<List<ChatMessage>, String> reply) {
        GatewayModel model = new GatewayModel() {
            public boolean configured() { return true; }
            public String model() { return "test-model"; }
            public String reply(String system, List<ChatMessage> history) { return reply.apply(history); }
        };
        var mapper = new ObjectMapper();
        var catalog = new KnowledgeCatalog(mapper);
        return new GatewayService(new SessionStore(), model,
            new SimulationRetriever(catalog), mapper, new CommandOrderValidator(catalog), true,
            new SessionContextLogger(mapper, false, ""));
    }
    private MockMvc mvc(GatewayService service) {
        return MockMvcBuilders.standaloneSetup(new GatewayController(service, new KnowledgeCatalog(new ObjectMapper()))).build();
    }

    @Test void listsLevelsForDropdown() throws Exception {
        // 关卡下拉数据源：与发布物 levels.json 同源，含本项目使用的 p03-l01。
        var mvc = mvc(service(h -> "x"));
        mvc.perform(get("/api/gateway/levels")).andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(18))
            .andExpect(jsonPath("$[?(@.id=='p03-l01')].title").isNotEmpty());
    }
    private static final String SCENE = """
        {"scene":"VLAN 实验","levelId":"",
         "devices":[{"id":"SW1","name":"S5700","type":"SWITCH","interfaces":["GigabitEthernet0/0/1"]},
                    {"id":"PC1","name":"PC-1","type":"PC","interfaces":["Ethernet0"],"ip":"192.168.1.10"}],
         "links":[{"aDevice":"PC1","aInterface":"Ethernet0","bDevice":"SW1","bInterface":"GigabitEthernet0/0/1"}]}
        """;
    private String create(MockMvc mvc) throws Exception {
        var body = mvc.perform(post("/api/gateway/sessions").contentType(MediaType.APPLICATION_JSON).content(SCENE))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return new ObjectMapper().readTree(body).path("sessionId").asText();
    }

    @Test void createsSessionWithAck() throws Exception {
        var mvc = mvc(service(h -> "已记住：1 台交换机与 1 台 PC 通过 GigabitEthernet0/0/1 相连。"));
        mvc.perform(post("/api/gateway/sessions").contentType(MediaType.APPLICATION_JSON).content(SCENE))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.sessionId").isNotEmpty())
            .andExpect(jsonPath("$.ack").value(org.hamcrest.Matchers.containsString("已记住")));
    }

    @Test void rejectsBlankSceneWithoutDevices() throws Exception {
        // 既无设备清单也无场景描述 → 仍拒绝。
        var mvc = mvc(service(h -> "x"));
        mvc.perform(post("/api/gateway/sessions").contentType(MediaType.APPLICATION_JSON)
            .content("{\"scene\":\"  \",\"devices\":[]}")).andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("INVALID_SCENE"));
    }

    @Test void freeTextSceneAcceptsAnyDeviceId() throws Exception {
        // 自由描述模式：无设备清单仅靠 scene 文字建会话，命令里的设备名不再校验。
        var mvc = mvc(service(h -> "Sysname\n<S1>\n[JUDGEMENT] OK 回显"));
        String id = create(mvc, "{\"scene\":\"有一台华为交换机 S1，PC1 接在它的 GigabitEthernet0/0/1 上。\",\"levelId\":\"\",\"devices\":[]}");
        mvc.perform(post("/api/gateway/sessions/" + id + "/commands").contentType(MediaType.APPLICATION_JSON)
            .content("{\"deviceId\":\"S1\",\"command\":\"system-view\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.prompt").value("<S1>"))
            .andExpect(jsonPath("$.judgement.verdict").value("OK"));
    }

    @Test void parsesEchoPromptAndJudgement() throws Exception {
        var mvc = mvc(service(h -> "Enter system view, return user view with Ctrl+Z.\n[SW1]\n[JUDGEMENT] OK 进入系统视图"));
        String id = create(mvc);
        mvc.perform(post("/api/gateway/sessions/" + id + "/commands").contentType(MediaType.APPLICATION_JSON)
            .content("{\"deviceId\":\"SW1\",\"command\":\"system-view\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.output").value("Enter system view, return user view with Ctrl+Z."))
            .andExpect(jsonPath("$.prompt").value("[SW1]"))
            .andExpect(jsonPath("$.judgement.verdict").value("OK"))
            .andExpect(jsonPath("$.judgement.reason").value("进入系统视图"))
            .andExpect(jsonPath("$.evidence").isArray())
            .andExpect(jsonPath("$.evidence.length()").value(0));   // 未绑关卡：无召回明细
    }

    @Test void flagsOrderError() throws Exception {
        var mvc = mvc(service(h -> "Error: The VLAN does not exist.\n[SW1-GigabitEthernet0/0/1]\n[JUDGEMENT] ORDER_ERROR 需先创建 VLAN 10"));
        String id = create(mvc);
        mvc.perform(post("/api/gateway/sessions/" + id + "/commands").contentType(MediaType.APPLICATION_JSON)
            .content("{\"deviceId\":\"SW1\",\"command\":\"port default vlan 10\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.judgement.verdict").value("ORDER_ERROR"));
    }

    @Test void fallsBackToKnownPromptWhenModelOmitsIt() throws Exception {
        // 第一轮先建立提示符 [SW1]，第二轮模型漏发提示符行时回落到上一提示符。
        var mvc = mvc(service(h -> {
            String last = h.get(h.size() - 1).content();
            return last.contains("system-view")
                ? "Enter system view.\n[SW1]\n[JUDGEMENT] OK 进入系统视图"
                : "% Unrecognized command.";   // 无提示符行、无判定行
        }));
        String id = create(mvc);
        mvc.perform(post("/api/gateway/sessions/" + id + "/commands").contentType(MediaType.APPLICATION_JSON)
            .content("{\"deviceId\":\"SW1\",\"command\":\"system-view\"}")).andExpect(jsonPath("$.prompt").value("[SW1]"));
        mvc.perform(post("/api/gateway/sessions/" + id + "/commands").contentType(MediaType.APPLICATION_JSON)
            .content("{\"deviceId\":\"SW1\",\"command\":\"bad\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.prompt").value("[SW1]"))
            .andExpect(jsonPath("$.output").value("% Unrecognized command."))
            .andExpect(jsonPath("$.judgement.verdict").value("OK"));   // 判定行缺失时默认 OK
    }

    @Test void hostDeviceDefaultsToWindowsPrompt() throws Exception {
        var mvc = mvc(service(h -> "Ping request could not find host.\nC:\\>\n[JUDGEMENT] ERROR 未配置网关"));
        String id = create(mvc);
        mvc.perform(post("/api/gateway/sessions/" + id + "/commands").contentType(MediaType.APPLICATION_JSON)
            .content("{\"deviceId\":\"PC1\",\"command\":\"ping 8.8.8.8\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.prompt").value("C:\\>"));
    }

    @Test void unknownSessionIsGone() throws Exception {
        var mvc = mvc(service(h -> "x"));
        mvc.perform(post("/api/gateway/sessions/" + UUID.randomUUID() + "/commands").contentType(MediaType.APPLICATION_JSON)
            .content("{\"deviceId\":\"SW1\",\"command\":\"system-view\"}"))
            .andExpect(status().isGone()).andExpect(jsonPath("$.code").value("SESSION_GONE"));
    }

    @Test void commandOnUnknownDeviceRejected() throws Exception {
        var mvc = mvc(service(h -> "x\n[SW1]\n[JUDGEMENT] OK ok"));
        String id = create(mvc);
        mvc.perform(post("/api/gateway/sessions/" + id + "/commands").contentType(MediaType.APPLICATION_JSON)
            .content("{\"deviceId\":\"NOPE\",\"command\":\"display vlan\"}"))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("UNKNOWN_DEVICE"));
    }

    @Test void deleteSessionThenGone() throws Exception {
        var mvc = mvc(service(h -> "x"));
        String id = create(mvc);
        mvc.perform(delete("/api/gateway/sessions/" + id)).andExpect(status().isOk());
        mvc.perform(post("/api/gateway/sessions/" + id + "/commands").contentType(MediaType.APPLICATION_JSON)
            .content("{\"deviceId\":\"SW1\",\"command\":\"system-view\"}")).andExpect(status().isGone());
    }

    /** 绑定关卡的会话：跳步命令被确定性门禁拦截，不消耗模型调用；补齐前置后放行。 */
    @Test void levelBoundOrderGateRejectsBeforeModelCall() throws Exception {
        var calls = new AtomicInteger();
        GatewayModel model = new GatewayModel() {
            public boolean configured() { return true; }
            public String model() { return "test-model"; }
            public String reply(String system, List<ChatMessage> history) {
                calls.incrementAndGet();
                return "Done.\n[SW1]\n[JUDGEMENT] OK 执行成功";
            }
        };
        var mapper = new ObjectMapper();
        // A：telnet 进入交换机；B：port default vlan 10，硬依赖 A。空 requiredView 避免视图推断干扰。
        var specs = List.of(
            new KnowledgeCatalog.CommandSpec("a-spec", "A", "a-task", "p03-l01", "SW1",
                "telnet 10.1.1.1", "", List.of(), List.of(), "supported", "verified"),
            new KnowledgeCatalog.CommandSpec("b-spec", "B", "b-task", "p03-l01", "SW1",
                "port default vlan 10", "", List.of("A"), List.of(), "supported", "verified"));
        var mvc = mvc(new GatewayService(new SessionStore(), model,
            new SimulationRetriever(new KnowledgeCatalog(mapper)), mapper, new CommandOrderValidator(specs), true,
            new SessionContextLogger(mapper, false, "")));
        String id = create(mvc, """
            {"scene":"VLAN 实验","levelId":"p03-l01",
             "devices":[{"id":"SW1","name":"S5700","type":"SWITCH","interfaces":["GigabitEthernet0/0/1"]}]}
            """);
        assertThat(calls.get()).isEqualTo(1);   // 仅场景初始化调用过一次模型

        // 跳步提交 B：门禁直接拒绝，不再调用模型，提示符不变。
        mvc.perform(post("/api/gateway/sessions/" + id + "/commands").contentType(MediaType.APPLICATION_JSON)
            .content("{\"deviceId\":\"SW1\",\"command\":\"port default vlan 10\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.judgement.verdict").value("ORDER_ERROR"))
            .andExpect(jsonPath("$.output").value(org.hamcrest.Matchers.containsString("前置")));
        assertThat(calls.get()).as("ORDER_ERROR must not reach the model").isEqualTo(1);

        // 先执行 A 并成功 → 状态提交；再执行 B 应放行到模型。
        mvc.perform(post("/api/gateway/sessions/" + id + "/commands").contentType(MediaType.APPLICATION_JSON)
            .content("{\"deviceId\":\"SW1\",\"command\":\"telnet 10.1.1.1\"}"))
            .andExpect(jsonPath("$.judgement.verdict").value("OK"));
        mvc.perform(post("/api/gateway/sessions/" + id + "/commands").contentType(MediaType.APPLICATION_JSON)
            .content("{\"deviceId\":\"SW1\",\"command\":\"port default vlan 10\"}"))
            .andExpect(jsonPath("$.judgement.verdict").value("OK"));
        assertThat(calls.get()).isEqualTo(3);   // 场景 + A + B，拒绝那次未消耗
    }

    private String create(MockMvc mvc, String sceneJson) throws Exception {
        var body = mvc.perform(post("/api/gateway/sessions").contentType(MediaType.APPLICATION_JSON).content(sceneJson))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return new ObjectMapper().readTree(body).path("sessionId").asText();
    }
}
