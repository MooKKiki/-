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
import java.util.ArrayList;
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
            new SimulationRetriever(catalog), catalog, mapper, new CommandOrderValidator(catalog), true,
            new SessionContextLogger(mapper, false, ""), 131072,
            new ContextCompressor(model, mapper, 131072, false, 0.8, 12, 4, 6000, 65536));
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

    @Test void completesCommandsForCurrentView() throws Exception {
        // Tab 补全：行首缩写按当前视图展开；设备必须属于当前场景。
        var mvc = mvc(service(h -> "x"));
        String id = create(mvc);
        mvc.perform(get("/api/gateway/sessions/" + id + "/completions")
                .param("deviceId", "SW1").param("line", "sys"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.line").value("system-view "))
            .andExpect(jsonPath("$.candidates[0]").value("system-view"));
        mvc.perform(get("/api/gateway/sessions/" + id + "/completions").param("deviceId", "NOPE"))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("UNKNOWN_DEVICE"));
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

    @Test void topologyPatchAddsDeviceAndLinkForLaterCommands() throws Exception {
        // 运行期点击新增设备：增量补丁写入后，该设备首次命令即通过校验，快照带型号与接线。
        var histories = new ArrayList<List<ChatMessage>>();
        var mvc = mvc(service(h -> { histories.add(h); return "Info: ok\n<S100>\n[JUDGEMENT] OK"; }));
        String id = create(mvc);
        mvc.perform(post("/api/gateway/sessions/" + id + "/topology").contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"devices":[{"id":"S100","name":"S5700","type":"SWITCH","interfaces":["GigabitEthernet0/0/1"]}],
                     "links":[{"aDevice":"S100","aInterface":"GigabitEthernet0/0/1",
                               "bDevice":"SW1","bInterface":"GigabitEthernet0/0/1"}]}
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("updated"))
            .andExpect(jsonPath("$.devices").value(3))
            .andExpect(jsonPath("$.links").value(2));

        mvc.perform(post("/api/gateway/sessions/" + id + "/commands").contentType(MediaType.APPLICATION_JSON)
            .content("{\"deviceId\":\"S100\",\"command\":\"display version\"}")).andExpect(status().isOk());

        String snapshot = histories.get(histories.size() - 1).get(0).content();
        assertThat(snapshot)
            .contains("S100 | SWITCH | 型号 S5700")
            .contains("S100.GigabitEthernet0/0/1 ↔ SW1.GigabitEthernet0/0/1");
    }

    @Test void topologyPatchReplacesDeviceModelInPlace() throws Exception {
        // 选错型号后原地换型号：设备 id 不变，快照更新型号且不影响其它设备。
        var histories = new ArrayList<List<ChatMessage>>();
        var mvc = mvc(service(h -> { histories.add(h); return "<SW1>\n[JUDGEMENT] OK"; }));
        String id = create(mvc);
        mvc.perform(post("/api/gateway/sessions/" + id + "/topology").contentType(MediaType.APPLICATION_JSON)
                .content("{\"devices\":[{\"id\":\"SW1\",\"name\":\"S3700\",\"type\":\"SWITCH\","
                    + "\"interfaces\":[\"GigabitEthernet0/0/1\"]}]}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.devices").value(2));

        mvc.perform(post("/api/gateway/sessions/" + id + "/commands").contentType(MediaType.APPLICATION_JSON)
            .content("{\"deviceId\":\"SW1\",\"command\":\"display version\"}")).andExpect(status().isOk());

        String snapshot = histories.get(histories.size() - 1).get(0).content();
        assertThat(snapshot).contains("SW1 | SWITCH | 型号 S3700").contains("PC1");
    }

    @Test void topologyPatchRemovesDeviceAndItsLinks() throws Exception {
        // 删除设备：命令立即判为未知设备，接线随设备一并清理，快照不再出现该设备。
        var histories = new ArrayList<List<ChatMessage>>();
        var mvc = mvc(service(h -> { histories.add(h); return "<SW1>\n[JUDGEMENT] OK"; }));
        String id = create(mvc);
        mvc.perform(post("/api/gateway/sessions/" + id + "/topology").contentType(MediaType.APPLICATION_JSON)
                .content("{\"removeDevices\":[\"PC1\"]}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.devices").value(1))
            .andExpect(jsonPath("$.links").value(0));

        mvc.perform(post("/api/gateway/sessions/" + id + "/commands").contentType(MediaType.APPLICATION_JSON)
                .content("{\"deviceId\":\"PC1\",\"command\":\"ipconfig\"}"))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("UNKNOWN_DEVICE"));

        mvc.perform(post("/api/gateway/sessions/" + id + "/commands").contentType(MediaType.APPLICATION_JSON)
            .content("{\"deviceId\":\"SW1\",\"command\":\"display version\"}")).andExpect(status().isOk());
        String snapshot = histories.get(histories.size() - 1).get(0).content();
        assertThat(snapshot).doesNotContain("PC1").doesNotContain("↔");
    }

    @Test void snapshotRendersExecutedCommandsAsText() throws Exception {
        // 自由描述模式下，快照必须把已确立步骤渲染成命令原文，而不是模型读不懂的 p03-l03-s0015。
        var histories = new ArrayList<List<ChatMessage>>();
        var mvc = mvc(service(h -> { histories.add(h); return "[S1]\n[JUDGEMENT] OK"; }));
        String id = create(mvc, "{\"scene\":\"2 台交换机 S1、S2 做 VLAN 互联。\",\"levelId\":\"p03-l03\",\"devices\":[]}");
        mvc.perform(post("/api/gateway/sessions/" + id + "/commands").contentType(MediaType.APPLICATION_JSON)
            .content("{\"deviceId\":\"S1\",\"command\":\"system-view\"}")).andExpect(status().isOk());
        mvc.perform(post("/api/gateway/sessions/" + id + "/commands").contentType(MediaType.APPLICATION_JSON)
            .content("{\"deviceId\":\"S1\",\"command\":\"vlan batch 10 20 30\"}")).andExpect(status().isOk());
        mvc.perform(post("/api/gateway/sessions/" + id + "/commands").contentType(MediaType.APPLICATION_JSON)
            .content("{\"deviceId\":\"S1\",\"command\":\"int Vlanif 10\"}")).andExpect(status().isOk());
        String snapshot = histories.get(3).get(0).content();
        assertThat(snapshot).contains("已执行：system-view; vlan batch 10 20 30").doesNotContain("p03-l03-s0015");
    }

    @Test void snapshotRendersHostAndInterfaceConfigs() throws Exception {
        // 快照必须带主机 MAC/DNS/主机名与服务、接口级 IP/VLAN/MAC，模型才能据此判定端口安全与三层互通。
        var histories = new ArrayList<List<ChatMessage>>();
        var mvc = mvc(service(h -> { histories.add(h); return "[SW1]\n[JUDGEMENT] OK"; }));
        String id = create(mvc, """
            {"scene":"VLAN 实验","levelId":"",
             "devices":[
               {"id":"SW1","type":"SWITCH","interfaces":["GigabitEthernet0/0/1"],
                "interfaceConfigs":[{"name":"GigabitEthernet0/0/1","vlan":10,"mode":"access"}]},
               {"id":"PC1","type":"PC","interfaces":["Ethernet0"],"ip":"192.168.1.10","mask":"255.255.255.0",
                "gateway":"192.168.1.1","mac":"5489-98e3-1e45","dns":"8.8.8.8","hostname":"PC-1"}],
             "links":[{"aDevice":"PC1","aInterface":"Ethernet0","bDevice":"SW1","bInterface":"GigabitEthernet0/0/1"}]}
            """);
        mvc.perform(post("/api/gateway/sessions/" + id + "/commands").contentType(MediaType.APPLICATION_JSON)
            .content("{\"deviceId\":\"SW1\",\"command\":\"display version\"}")).andExpect(status().isOk());
        String snapshot = histories.get(1).get(0).content();
        assertThat(snapshot)
            .contains("主机名 PC-1").contains("MAC 5489-98e3-1e45").contains("DNS 8.8.8.8")
            .contains("网关 192.168.1.1").contains("接口配置 GigabitEthernet0/0/1 vlan 10 mode access");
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
        var catalog = new KnowledgeCatalog(mapper);
        // A：telnet 进入交换机；B：port default vlan 10，硬依赖 A。空 requiredView 避免视图推断干扰。
        var specs = List.of(
            new KnowledgeCatalog.CommandSpec("a-spec", "A", "a-task", "p03-l01", "SW1",
                "telnet 10.1.1.1", "", List.of(), List.of(), "supported", "verified"),
            new KnowledgeCatalog.CommandSpec("b-spec", "B", "b-task", "p03-l01", "SW1",
                "port default vlan 10", "", List.of("A"), List.of(), "supported", "verified"));
        var mvc = mvc(new GatewayService(new SessionStore(), model,
            new SimulationRetriever(catalog), catalog, mapper,
            new CommandOrderValidator(specs), true,
            new SessionContextLogger(mapper, false, ""), 131072,
            new ContextCompressor(model, mapper, 131072, false, 0.8, 12, 4, 6000, 65536)));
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

    /** 已注册命令的 verdict 由确定性门禁给出：模型误判 ERROR 也被覆盖为 OK，缩写写法同样命中。 */
    @Test void registeredCommandVerdictIsDeterministic() throws Exception {
        var model = new GatewayModel() {
            public boolean configured() { return true; }
            public String model() { return "test-model"; }
            public String reply(String system, List<ChatMessage> history) {
                return "Error: fake\n[SW1]\n[JUDGEMENT] ERROR 模型误判";
            }
        };
        var mapper = new ObjectMapper();
        var catalog = new KnowledgeCatalog(mapper);
        var specs = List.of(
            new KnowledgeCatalog.CommandSpec("a-spec", "A", "a-task", "p03-l01", "SW1",
                "interface Vlanif 10", "", List.of(), List.of(), "supported", "verified"));
        var mvc = mvc(new GatewayService(new SessionStore(), model,
            new SimulationRetriever(catalog), catalog, mapper,
            new CommandOrderValidator(specs), true,
            new SessionContextLogger(mapper, false, ""), 131072,
            new ContextCompressor(model, mapper, 131072, false, 0.8, 12, 4, 6000, 65536)));
        String id = create(mvc, """
            {"scene":"三层实验","levelId":"p03-l01",
             "devices":[{"id":"SW1","name":"S5700","type":"SWITCH","interfaces":["GigabitEthernet0/0/1"]}]}
            """);
        mvc.perform(post("/api/gateway/sessions/" + id + "/commands").contentType(MediaType.APPLICATION_JSON)
            .content("{\"deviceId\":\"SW1\",\"command\":\"int Vlanif 10\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.judgement.verdict").value("OK"))
            .andExpect(jsonPath("$.output").value("Error: fake"));
    }

    /** 第四关三层命令：服务端按确定性引擎判 OK，并只下发本设备的 view + layer3。 */
    @Test void l3CommandsReturnDeterministicState() throws Exception {
        var mvc = mvc(service(h -> "ok\n<S2>\n[JUDGEMENT] OK"));
        String id = create(mvc, """
            {"scene":"三层实验","levelId":"",
             "devices":[{"id":"S2","name":"S5700","type":"SWITCH","interfaces":["GigabitEthernet0/0/1"]},
                        {"id":"PC1","name":"PC-1","type":"PC","interfaces":["Ethernet0"]}]}
            """);

        mvc.perform(post("/api/gateway/sessions/" + id + "/commands").contentType(MediaType.APPLICATION_JSON)
                .content("{\"deviceId\":\"S2\",\"command\":\"system-view\"}"))
            .andExpect(jsonPath("$.judgement.verdict").value("OK"))
            .andExpect(jsonPath("$.prompt").value("[S2]"))
            .andExpect(jsonPath("$.state.devices.length()").value(1))
            .andExpect(jsonPath("$.state.devices[0].id").value("S2"))
            .andExpect(jsonPath("$.state.devices[0].view").value("system"));

        mvc.perform(post("/api/gateway/sessions/" + id + "/commands").contentType(MediaType.APPLICATION_JSON)
                .content("{\"deviceId\":\"S2\",\"command\":\"interface Vlanif 10\"}"))
            .andExpect(jsonPath("$.judgement.verdict").value("OK"))
            .andExpect(jsonPath("$.prompt").value("[S2-Vlanif10]"))
            .andExpect(jsonPath("$.state.devices[0].view").value("if:Vlanif10"));

        mvc.perform(post("/api/gateway/sessions/" + id + "/commands").contentType(MediaType.APPLICATION_JSON)
                .content("{\"deviceId\":\"S2\",\"command\":\"ip address 192.168.1.14 255.255.255.240\"}"))
            .andExpect(jsonPath("$.judgement.verdict").value("OK"))
            .andExpect(jsonPath("$.state.devices[0].layer3[0].name").value("Vlanif10"))
            .andExpect(jsonPath("$.state.devices[0].layer3[0].ip").value("192.168.1.14"))
            .andExpect(jsonPath("$.state.devices[0].layer3[0].mask").value("255.255.255.240"))
            .andExpect(jsonPath("$.state.devices[0].layer3[0].up").value(true));

        // 失败命令不带 state，避免覆盖本地已执行状态。
        mvc.perform(post("/api/gateway/sessions/" + id + "/commands").contentType(MediaType.APPLICATION_JSON)
                .content("{\"deviceId\":\"S2\",\"command\":\"ip address 300.1.1.1 255.255.255.0\"}"))
            .andExpect(jsonPath("$.judgement.verdict").value("ERROR"))
            .andExpect(jsonPath("$.state").doesNotExist());

        // undo 后 layer3 为空数组（清空，不是不关心）。
        mvc.perform(post("/api/gateway/sessions/" + id + "/commands").contentType(MediaType.APPLICATION_JSON)
                .content("{\"deviceId\":\"S2\",\"command\":\"undo ip address\"}"))
            .andExpect(jsonPath("$.judgement.verdict").value("OK"))
            .andExpect(jsonPath("$.state.devices[0].layer3.length()").value(0));
    }

    /** PC 没有 CLI 视图：即使命令可识别也不下发 state。 */
    @Test void pcCommandsCarryNoState() throws Exception {
        var mvc = mvc(service(h -> "ok\nC:\\>\n[JUDGEMENT] OK"));
        String id = create(mvc, """
            {"scene":"三层实验","levelId":"",
             "devices":[{"id":"PC1","name":"PC-1","type":"PC","interfaces":["Ethernet0"]}]}
            """);
        mvc.perform(post("/api/gateway/sessions/" + id + "/commands").contentType(MediaType.APPLICATION_JSON)
                .content("{\"deviceId\":\"PC1\",\"command\":\"system-view\"}"))
            .andExpect(jsonPath("$.judgement.verdict").value("OK"))
            .andExpect(jsonPath("$.state").doesNotExist());
    }

    /** 快照式：运行期 /scene 新增设备后，后续命令的 UNKNOWN_DEVICE 校验自动反映新拓扑。 */
    @Test void sceneUpdateAddsDeviceForLaterCommands() throws Exception {
        var mvc = mvc(service(h -> "ok\n[R1]\n[JUDGEMENT] OK x"));
        String id = create(mvc);   // 初始场景无 R1
        mvc.perform(post("/api/gateway/sessions/" + id + "/commands").contentType(MediaType.APPLICATION_JSON)
            .content("{\"deviceId\":\"R1\",\"command\":\"system-view\"}"))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("UNKNOWN_DEVICE"));

        mvc.perform(post("/api/gateway/sessions/" + id + "/scene").contentType(MediaType.APPLICATION_JSON)
            .content("{\"scene\":\"VLAN 实验\",\"levelId\":\"\",\"devices\":[{\"id\":\"R1\",\"type\":\"ROUTER\"}]}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("updated"));

        mvc.perform(post("/api/gateway/sessions/" + id + "/commands").contentType(MediaType.APPLICATION_JSON)
            .content("{\"deviceId\":\"R1\",\"command\":\"system-view\"}"))
            .andExpect(status().isOk());
    }

    @Test void sceneUpdateRejectsInvalidSceneAndGoneSession() throws Exception {
        var mvc = mvc(service(h -> "x"));
        String id = create(mvc);
        mvc.perform(post("/api/gateway/sessions/" + id + "/scene").contentType(MediaType.APPLICATION_JSON)
            .content("{\"scene\":\"  \",\"devices\":[]}"))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_SCENE"));
        mvc.perform(post("/api/gateway/sessions/" + UUID.randomUUID() + "/scene").contentType(MediaType.APPLICATION_JSON)
            .content(SCENE)).andExpect(status().isGone()).andExpect(jsonPath("$.code").value("SESSION_GONE"));
    }

    /** 流式提交：sink.token 推原始增量（含协议行，由前端剔离），done 返回与 submit 一致的干净结果。 */
    @Test void submitStreamCarriesRawTokensAndCleanDone() {
        var svc = service(h -> "Enter system view.\n[SW1]\n[JUDGEMENT] OK 进入系统视图");
        var scene = new GatewayTypes.SceneRequest("VLAN 实验", "",
            List.of(new GatewayTypes.DeviceSpec("SW1", "S5700", "SWITCH", List.of(), "", "", "",
                null, null, null, List.of(), List.of())), List.of());
        var sid = UUID.fromString(svc.createSession(scene).sessionId());
        var echo = new StringBuilder();
        final String[] rawDone = {null};
        final int[] ctx = {-1};
        var resp = svc.submitStream(sid, new GatewayTypes.CommandRequest("SW1", "system-view"),
            new GatewayService.StreamSink() {
                public void evidence(java.util.List<GatewayTypes.RagChunk> chunks, long ragMs) { }
                public void token(String d) { echo.append(d); }
                public void done(GatewayTypes.CommandResponse r, long modelMs, int contextCount, String raw) {
                    rawDone[0] = raw; ctx[0] = contextCount;
                }
            });
        assertThat(resp.output()).isEqualTo("Enter system view.");      // 干净回显（无提示符/[JUDGEMENT]）
        assertThat(resp.prompt()).isEqualTo("[SW1]");
        assertThat(resp.judgement().verdict()).isEqualTo("OK");
        assertThat(echo.toString()).contains("Enter system view").contains("[JUDGEMENT]");  // 流式为原始文本
        assertThat(rawDone[0]).contains("[JUDGEMENT]");
        assertThat(ctx[0]).isGreaterThan(0);                              // 快照+窗口+本轮
    }

    @Test void streamEndpointStartsAsyncEventStream() throws Exception {
        var mvc = mvc(service(h -> "ok\n[SW1]\n[JUDGEMENT] OK x"));
        String id = create(mvc);
        mvc.perform(post("/api/gateway/sessions/" + id + "/commands/stream").contentType(MediaType.APPLICATION_JSON)
            .content("{\"deviceId\":\"SW1\",\"command\":\"system-view\"}"))
            .andExpect(request().asyncStarted());
    }

    private String create(MockMvc mvc, String sceneJson) throws Exception {
        var body = mvc.perform(post("/api/gateway/sessions").contentType(MediaType.APPLICATION_JSON).content(sceneJson))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return new ObjectMapper().readTree(body).path("sessionId").asText();
    }
}
