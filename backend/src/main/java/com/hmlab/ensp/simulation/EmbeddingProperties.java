package com.hmlab.ensp.simulation;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.ConstructorBinding;

/** 向量召回服务配置，对应 config/ai.local.yml 的 simulation.embedding。 */
@ConfigurationProperties("simulation.embedding")
public record EmbeddingProperties(boolean enabled, String baseUrl, String model, int dimension,
                                  String apiKey, int timeoutSeconds) {
    @ConstructorBinding
    public EmbeddingProperties {}

    @Override public String toString() { return "EmbeddingProperties[credentials=REDACTED]"; }
}
