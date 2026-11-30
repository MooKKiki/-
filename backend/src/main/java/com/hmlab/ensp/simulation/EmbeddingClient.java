package com.hmlab.ensp.simulation;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * OpenAI 兼容 /embeddings 客户端，仅用于检索期把查询文本转成查询向量。
 * 失败时返回空并在日志中说明，由检索器降级为纯 BM25，不阻断命令。
 */
@Component
public class EmbeddingClient {
    private static final Logger log = LoggerFactory.getLogger(EmbeddingClient.class);
    private final EmbeddingProperties properties;
    private final ObjectMapper mapper;
    private final HttpClient http;

    public EmbeddingClient(EmbeddingProperties properties, ObjectMapper mapper) {
        this.properties = properties;
        this.mapper = mapper;
        this.http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5))
            .followRedirects(HttpClient.Redirect.NEVER).build();
        if (configured()) {
            log.info("[向量] embedding 已启用 model={} 维度={} 地址={}", properties.model(), properties.dimension(),
                properties.baseUrl());
        } else {
            log.warn("[向量] embedding 未启用（enabled={}，地址/模型/密钥缺一不可），检索将只走 BM25",
                properties.enabled());
        }
    }

    private static boolean present(String value) { return value != null && !value.isBlank(); }

    public boolean configured() {
        return properties.enabled() && present(properties.baseUrl()) && present(properties.model())
            && present(properties.apiKey()) && properties.dimension() > 0;
    }

    /** 单条文本向量化；任何异常都返回空，避免把外部服务故障暴露给命令链路。 */
    public Optional<double[]> embed(String text) {
        if (!configured() || !present(text)) return Optional.empty();
        try {
            int timeout = properties.timeoutSeconds() > 0 ? properties.timeoutSeconds() : 10;
            URI endpoint = URI.create(properties.baseUrl().replaceAll("/+$", "") + "/embeddings");
            String body = mapper.writeValueAsString(Map.of("model", properties.model(), "input", List.of(text)));
            var request = HttpRequest.newBuilder(endpoint).timeout(Duration.ofSeconds(timeout))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + properties.apiKey())
                .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8)).build();
            var response = http.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                log.warn("[向量] embedding 服务返回 HTTP {}，本轮跳过向量路", response.statusCode());
                return Optional.empty();
            }
            var values = mapper.readTree(response.body()).path("data").path(0).path("embedding");
            if (!values.isArray() || values.size() != properties.dimension()) {
                log.warn("[向量] embedding 维度与发布物不一致（期望 {}），本轮跳过向量路", properties.dimension());
                return Optional.empty();
            }
            double[] vector = new double[values.size()];
            for (int i = 0; i < values.size(); i++) vector[i] = values.get(i).asDouble();
            return Optional.of(vector);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return Optional.empty();
        } catch (Exception ex) {
            log.warn("[向量] embedding 调用失败，本轮跳过向量路：{}", ex.toString());
            return Optional.empty();
        }
    }
}
