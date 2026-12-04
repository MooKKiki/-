package com.hmlab.ensp.simulation;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.ConstructorBinding;

/** 在线 Reranker 配置，对应 config/ai.local.yml 的 simulation.rerank。 */
@ConfigurationProperties("simulation.rerank")
public record RerankProperties(boolean enabled, String protocol, String baseUrl, String model,
                               String apiKey, int timeoutSeconds, int topN) {
    @ConstructorBinding
    public RerankProperties {
        protocol = (protocol == null || protocol.isBlank()) ? "cohere" : protocol.trim().toLowerCase();
        timeoutSeconds = timeoutSeconds > 0 ? timeoutSeconds : 5;
        topN = topN > 0 ? topN : 20;
    }

    @Override public String toString() { return "RerankProperties[credentials=REDACTED]"; }
}
