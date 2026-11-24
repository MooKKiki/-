package com.hmlab.ensp.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;
import java.nio.charset.Charset;

@Validated
@ConfigurationProperties("ensp.device")
public record DeviceProperties(@NotBlank String id, @NotBlank String name,
                               @Valid @NotNull Terminal terminal, @Valid @NotNull Monitor monitor) {
    public record Terminal(@NotBlank String protocol, @NotBlank String host,
                           @Min(1) @Max(65535) int port, @NotBlank String charset) {
        public Terminal { if (charset != null) Charset.forName(charset); }
    }
    public record Monitor(@NotBlank String protocol, @NotBlank String host,
                          @Min(1) @Max(65535) int port,
                          @Min(500) long pollIntervalMs, @Min(1000) long staleAfterMs) {}
}
