package com.hmlab.ensp.gateway;

import com.hmlab.ensp.gateway.GatewayTypes.ChatMessage;
import java.util.List;

/** 大模型对话调用抽象，便于测试注入假实现。 */
public interface GatewayModel {
    boolean configured();
    String model();
    /** 以 system 为首、history 为多轮上下文发送一次纯文本对话，返回 assistant 文本。 */
    String reply(String system, List<ChatMessage> history);
}
