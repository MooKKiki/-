package com.hmlab.ensp.simulation;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;

@Validated
@ConfigurationProperties("simulation.ai")
public record AiProperties(String baseUrl, String model, String apiKey,
                           @Min(5) @Max(180) int timeoutSeconds) {
    @Override public String toString() { return "AiProperties[credentials=REDACTED]"; }
}
