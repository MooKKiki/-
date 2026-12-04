package com.hmlab.ensp.gateway;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * 大模型中间层（gateway）的数据契约：机房场景初始化、终端命令提交与其内部消息模型。
 * 回显与命令合法性由大模型判定；绑定关卡时的 A→B→C 先后关系另由确定性命令注册表拦截，
 * 后端只做入参校验、会话记忆、顺序门禁、RAG 注入与响应解析。
 */
public final class GatewayTypes {
    private GatewayTypes() {}

    /** 对话消息，role 取 user/assistant（system 由提示词单独承载，不入历史）。 */
    public record ChatMessage(String role, String content) {}

    /** 单个接口的初始配置：mode 取 access/trunk；vlan 为 access VLAN；mac 用于端口安全等场景。 */
    public record InterfaceSpec(String name, String ip, String mask, String mac,
                                Integer vlan, String mode) {}

    /** 机房侧一台设备：type 取 SWITCH/ROUTER/PC/SERVER。
     * ip/mask/gateway/dns/mac 为主机级配置（PC/服务器）；interfaceConfigs 描述路由器/交换机的接口级配置。 */
    public record DeviceSpec(String id, String name, String type, List<String> interfaces,
                             String ip, String mask, String gateway,
                             String mac, String dns, String hostname,
                             List<InterfaceSpec> interfaceConfigs, List<String> services) {}

    /** 一条物理连线：aDevice.aInterface 接 bDevice.bInterface。 */
    public record LinkSpec(String aDevice, String aInterface, String bDevice, String bInterface) {}

    /** 场景初始化请求：scene 为实验名，也可在自由描述模式下整段写场景文字；levelId 可选，用于绑定 docx 知识库关卡做 RAG。
     * devices 可为空（自由描述模式），但 scene 描述与 devices 清单至少其一非空。 */
    public record SceneRequest(String scene, String levelId, List<DeviceSpec> devices, List<LinkSpec> links) {}

    /** 运行期增量拓扑变更：机房点击/新增/换型号/删除设备、增删接线时逐条推送，不必重传整份场景。
     * devices 按 id 新增或覆盖（同 id 即替换该设备的型号/类型/接口），removeDevices 删除设备并连带删除其接线；
     * links 新增接线，removeLinks 删除接线（两端顺序无关）。 */
    public record TopologyPatch(List<DeviceSpec> devices, List<String> removeDevices,
                                List<LinkSpec> links, List<LinkSpec> removeLinks) {}

    /** 增量拓扑变更结果：devices/links 为应用后的总数，供机房核对本地画布是否与服务端一致。 */
    public record TopologyResult(String status, int devices, int links) {}

    /** 场景初始化响应：ack 为模型对拓扑的中文复述，供机房侧确认模型已正确记住场景。 */
    public record SessionAck(String sessionId, String ack) {}

    /** 终端命令请求：在某台设备上敲入的一行命令。 */
    public record CommandRequest(String deviceId, String command) {}

    /** 模型对本条命令的判定：verdict 取 OK/ERROR/ORDER_ERROR，reason 为中文依据。 */
    public record Judgement(String verdict, String reason) {}

    /** 单个三层接口的配置；mask 为点分十进制，up 表示接口是否处于 up 状态。 */
    public record Layer3State(String name, String ip, String mask, boolean up) {}

    /** 一台设备的运行期状态：view 为内部规范视图，layer3 为该设备三层配置的全量数组。 */
    public record DeviceState(String view, List<Layer3State> layer3) {
        public DeviceState {
            layer3 = layer3 == null ? List.of() : List.copyOf(layer3);
        }
    }

    /** 下发到客户端的单设备状态：id 与建会话时的 devices[].id 一致。 */
    public record DeviceStateDto(String id, String view, List<Layer3State> layer3) {}

    /** 命令回包中的状态投影：只含本条命令操作的设备；非 OK 回包不下发。 */
    public record CommandState(List<DeviceStateDto> devices) {}

    /** 终端命令响应：output 为纯文本回显，prompt 为设备最新提示符，judgement 为判定摘要，
     * evidence 为本次 RAG 召回并注入给模型的教材 chunk 明细（未绑关卡/被门禁拦截时为空数组），
     * state 仅在 verdict=OK 且命令由确定性状态引擎识别时下发（含被操作设备的 view + layer3）。 */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record CommandResponse(String output, String prompt, Judgement judgement, List<RagChunk> evidence,
                                  CommandState state) {}

    /** 一条 RAG 召回 chunk：score 为 RRF 融合分（越大越相关），content 为扩块后注入模型的完整教材原文。 */
    public record RagChunk(String id, double score, String type, String reviewStatus, String source, String content) {}

    /** Tab 补全响应：line 为按唯一候选补全后的整行（无唯一候选时原样返回），
     * candidates 为当前设备当前视图下与该行前缀匹配的命令（空前缀时为该视图全部可用命令）。 */
    public record CompletionResponse(String line, List<String> candidates) {}
}
