package com.hmlab.ensp.gateway;

import com.hmlab.ensp.gateway.GatewayTypes.ChatMessage;
import java.util.List;
import java.util.function.Consumer;

/** 大模型对话调用抽象，便于测试注入假实现。 */
public interface GatewayModel {
    boolean configured();
    String model();
    /** 以 system 为首、history 为多轮上下文发送一次纯文本对话，返回 assistant 文本。 */
    String reply(String system, List<ChatMessage> history);
    /**
     * 流式对话：模型每生成一段增量就回调 onDelta（原始文本，含尾部提示符行与 [JUDGEMENT] 行）。
     * 默认实现退化为一次性回调完整回复，便于假模型复用 reply；真实客户端覆盖为真流式。
     */
    default void replyStream(String system, List<ChatMessage> history, Consumer<String> onDelta) {
        onDelta.accept(reply(system, history));
    }
}
