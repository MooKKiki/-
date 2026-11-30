package com.hmlab.ensp.simulation;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import org.springframework.boot.context.properties.bind.ConstructorBinding;

@Validated
@ConfigurationProperties("simulation.ai")
public record AiProperties(String baseUrl, String model, String apiKey,
                           @Min(5) @Max(180) int timeoutSeconds, boolean includeStreamUsage) {
    @ConstructorBinding
    public AiProperties {}
    public AiProperties(String baseUrl, String model, String apiKey, int timeoutSeconds) {
        this(baseUrl, model, apiKey, timeoutSeconds, true);
    }
    @Override public String toString() { return "AiProperties[credentials=REDACTED]"; }
}
