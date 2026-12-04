package com.hmlab.ensp.simulation;

import com.fasterxml.jackson.databind.JsonNode;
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
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 在线 Reranker 客户端，支持 Cohere/Jina 风格与 DashScope 风格两种协议。
 *
 * <p>任何异常都返回空列表，由检索器保持 RRF 原排序，避免外部服务故障影响命令链路。</p>
 */
@Component
public class RerankClient implements Reranker {
    private static final Logger log = LoggerFactory.getLogger(RerankClient.class);
    private static final int MAX_DOC_CHARS = 1500;

    private final RerankProperties properties;
    private final ObjectMapper mapper;
    private final HttpClient http;

    public RerankClient(RerankProperties properties, ObjectMapper mapper) {
        this.properties = properties;
        this.mapper = mapper;
        this.http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5))
            .followRedirects(HttpClient.Redirect.NEVER).build();
        if (configured()) {
            log.info("[精排] reranker 已启用 protocol={} model={} 地址={} topN={}",
                properties.protocol(), properties.model(), properties.baseUrl(), properties.topN());
        } else {
            log.info("[精排] reranker 未启用（enabled={}，地址/模型/密钥缺一不可），检索使用纯 RRF 排序",
                properties.enabled());
        }
    }

    private static boolean present(String value) { return value != null && !value.isBlank(); }

    @Override
    public boolean configured() {
        return properties.enabled() && present(properties.baseUrl()) && present(properties.model())
            && present(properties.apiKey());
    }

    @Override
    public List<Hit> rerank(String query, List<String> documents, int topN) {
        if (!configured() || !present(query) || documents == null || documents.isEmpty()) {
            return List.of();
        }
        try {
            int limit = Math.min(documents.size(), properties.topN());
            if (topN > 0) limit = Math.min(limit, topN);
            List<String> docs = documents.stream()
                .map(doc -> doc == null ? "" : (doc.length() > MAX_DOC_CHARS ? doc.substring(0, MAX_DOC_CHARS) : doc))
                .toList();
            String body = mapper.writeValueAsString(requestBody(query, docs, limit));
            var request = HttpRequest.newBuilder(endpoint())
                .timeout(Duration.ofSeconds(properties.timeoutSeconds()))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + properties.apiKey())
                .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8)).build();
            long tStart = System.nanoTime();
            var response = http.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            long elapsedMs = (System.nanoTime() - tStart) / 1_000_000;
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                log.warn("[精排] reranker 返回 HTTP {}（{}ms，地址={}），本轮保持 RRF 排序",
                    response.statusCode(), elapsedMs, endpoint());
                return List.of();
            }
            return parse(response.body(), documents.size());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return List.of();
        } catch (Exception ex) {
            log.warn("[精排] reranker 调用失败，本轮保持 RRF 排序：{}", ex.toString());
            return List.of();
        }
    }

    private Map<String, Object> requestBody(String query, List<String> documents, int limit) {
        if ("dashscope".equals(properties.protocol())) {
            Map<String, Object> input = new LinkedHashMap<>();
            input.put("query", query);
            input.put("documents", documents);
            Map<String, Object> parameters = new LinkedHashMap<>();
            parameters.put("return_documents", false);
            parameters.put("top_n", limit);
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("model", properties.model());
            body.put("input", input);
            body.put("parameters", parameters);
            return body;
        }
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", properties.model());
        body.put("query", query);
        body.put("documents", documents);
        body.put("top_n", limit);
        body.put("return_documents", false);
        return body;
    }

    private URI endpoint() {
        String base = properties.baseUrl().replaceAll("/+$", "");
        if ("dashscope".equals(properties.protocol())) {
            if (base.contains("/services/rerank")) return URI.create(base);
            // DashScope 的 rerank 走原生 API，不在 compatible-mode 下；兼容误填兼容模式地址的情况。
            int compatible = base.indexOf("/compatible-mode/");
            if (compatible >= 0) base = base.substring(0, compatible);
            return URI.create(base + "/api/v1/services/rerank/text-rerank/text-rerank");
        }
        return URI.create(base.endsWith("/rerank") ? base : base + "/rerank");
    }

    private List<Hit> parse(String responseBody, int documentCount) throws Exception {
        JsonNode root = mapper.readTree(responseBody);
        JsonNode results = root.path("results");
        if (!results.isArray()) {
            results = root.path("output").path("results");
        }
        if (!results.isArray()) {
            log.warn("[精排] reranker 响应缺少 results 字段，本轮保持 RRF 排序");
            return List.of();
        }
        List<Hit> hits = new ArrayList<>();
        for (JsonNode item : results) {
            int index = item.path("index").asInt(-1);
            JsonNode scoreNode = item.has("relevance_score") ? item.path("relevance_score") : item.path("score");
            if (index < 0 || index >= documentCount || !scoreNode.isNumber()) {
                continue;
            }
            hits.add(new Hit(index, scoreNode.asDouble()));
        }
        return hits;
    }
}
