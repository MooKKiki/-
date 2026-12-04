package com.hmlab.ensp.gateway;

import com.hmlab.ensp.gateway.GatewayTypes.ChatMessage;
import java.util.List;

/**
 * 粗粒度 token 估算：中文按 0.6、其余字符按 0.3 折算，仅用于上下文预算判断与日志观测，
 * 不代表上游真实分词。压缩触发线基于该估算并预留安全余量，误差由上游溢出兜底。
 */
final class TokenEstimator {
    private TokenEstimator() {}

    static int estimate(String s) {
        if (s == null || s.isEmpty()) return 0;
        int cjk = 0;
        for (int i = 0; i < s.length(); i++)
            if (Character.UnicodeScript.of(s.charAt(i)) == Character.UnicodeScript.HAN) cjk++;
        return (int) Math.round(cjk * 0.6 + (s.length() - cjk) * 0.3);
    }

    static int estimate(List<ChatMessage> messages) {
        int total = 0;
        for (ChatMessage m : messages) total += estimate(m.content());
        return total;
    }
}
