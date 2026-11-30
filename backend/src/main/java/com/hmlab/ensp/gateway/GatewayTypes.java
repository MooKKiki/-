package com.hmlab.ensp.gateway;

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

    /** 机房侧一台设备：type 取 SWITCH/ROUTER/PC/SERVER，PC/服务器可带初始 IP 配置。 */
    public record DeviceSpec(String id, String name, String type, List<String> interfaces,
                             String ip, String mask, String gateway) {}

    /** 一条物理连线：aDevice.aInterface 接 bDevice.bInterface。 */
    public record LinkSpec(String aDevice, String aInterface, String bDevice, String bInterface) {}

    /** 场景初始化请求：scene 为实验名，也可在自由描述模式下整段写场景文字；levelId 可选，用于绑定 docx 知识库关卡做 RAG。
     * devices 可为空（自由描述模式），但 scene 描述与 devices 清单至少其一非空。 */
    public record SceneRequest(String scene, String levelId, List<DeviceSpec> devices, List<LinkSpec> links) {}

    /** 场景初始化响应：ack 为模型对拓扑的中文复述，供机房侧确认模型已正确记住场景。 */
    public record SessionAck(String sessionId, String ack) {}

    /** 终端命令请求：在某台设备上敲入的一行命令。 */
    public record CommandRequest(String deviceId, String command) {}

    /** 模型对本条命令的判定：verdict 取 OK/ERROR/ORDER_ERROR，reason 为中文依据。 */
    public record Judgement(String verdict, String reason) {}

    /** 终端命令响应：output 为纯文本回显，prompt 为设备最新提示符，judgement 为判定摘要，
     * evidence 为本次 RAG 召回并注入给模型的教材 chunk 明细（未绑关卡/被门禁拦截时为空数组）。 */
    public record CommandResponse(String output, String prompt, Judgement judgement, List<RagChunk> evidence) {}

    /** 一条 RAG 召回 chunk：score 为 RRF 融合分（越大越相关），content 为扩块后注入模型的完整教材原文。 */
    public record RagChunk(String id, double score, String type, String reviewStatus, String source, String content) {}
}
