package com.hmlab.ensp.simulation;

import com.fasterxml.jackson.databind.*;
import org.springframework.stereotype.Component;
import java.net.URI;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import static com.hmlab.ensp.simulation.SimulationTypes.*;

@Component
public class CompatibleAiClient implements AnalysisClient {
    private final AiProperties properties;
    private final ObjectMapper mapper;
    private final HttpClient http;
    public CompatibleAiClient(AiProperties properties, ObjectMapper mapper) {
        this.properties = properties;
        this.mapper = mapper.copy().enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .enable(DeserializationFeature.FAIL_ON_MISSING_CREATOR_PROPERTIES)
            .enable(DeserializationFeature.FAIL_ON_NULL_CREATOR_PROPERTIES)
            .disable(MapperFeature.ALLOW_COERCION_OF_SCALARS);
        this.http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10))
            .followRedirects(HttpClient.Redirect.NEVER).build();
    }
    private boolean present(String s) { return s != null && !s.isBlank(); }
    @Override public boolean configured() {
        return present(properties.baseUrl()) && present(properties.model()) && present(properties.apiKey());
    }
    @Override public String model() { return properties.model() == null ? "" : properties.model(); }
    @Override public Analysis analyze(State state, Event event) {
        if (!configured()) throw new SimulationException("AI_NOT_CONFIGURED","请先在后端配置 AI_BASE_URL、AI_MODEL、AI_API_KEY，再重启服务。",503);
        try {
            URI endpoint = URI.create(properties.baseUrl().replaceAll("/+$", "") + "/chat/completions");
            boolean local = "127.0.0.1".equals(endpoint.getHost()) || "localhost".equals(endpoint.getHost());
            if (!("https".equals(endpoint.getScheme()) || (local && "http".equals(endpoint.getScheme())))
                || endpoint.getUserInfo() != null || endpoint.getQuery() != null || endpoint.getFragment() != null)
                throw new SimulationException("AI_ENDPOINT_INVALID","模型地址必须为 HTTPS API 基础地址；本地测试可用 HTTP。",503);
            var requestBody = Map.of("model", properties.model(), "stream", false,
                "response_format", Map.of("type","json_object"),
                "messages", List.of(Map.of("role","system","content",SimulationPrompt.SYSTEM),
                Map.of("role","user","content",mapper.writeValueAsString(Map.of("state",state,"event",event)))));
            var request = HttpRequest.newBuilder(endpoint).timeout(Duration.ofSeconds(properties.timeoutSeconds()))
                .header("Content-Type","application/json").header("Authorization","Bearer " + properties.apiKey())
                .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(requestBody), StandardCharsets.UTF_8)).build();
            var response = http.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                String hint = switch(response.statusCode()) {
                    case 401,403 -> "模型认证失败，请检查本地 API Key 和服务权限。";
                    case 429 -> "模型服务限流或额度不足，请检查账户后手动重试。";
                    default -> "模型请求失败（HTTP " + response.statusCode() + "），请检查地址、模型和 JSON 模式兼容性。";
                };
                throw new SimulationException("AI_UPSTREAM_ERROR",hint,502);
            }
            if (response.body().length() > 200000) throw new IllegalArgumentException("oversized response");
            var root = mapper.readTree(response.body());
            var choice = root.path("choices").path(0);
            if (!"stop".equals(choice.path("finish_reason").asText()))
                throw new SimulationException("AI_INCOMPLETE","模型响应未正常结束，本次状态未提交。",502);
            var content = choice.path("message").path("content");
            if (!content.isTextual()) throw new IllegalArgumentException("missing JSON content");
            return mapper.readValue(content.textValue(),Analysis.class);
        } catch (SimulationException ex) { throw ex; }
        catch (HttpTimeoutException ex) { throw new SimulationException("AI_TIMEOUT","模型响应超时，状态未改变；不会自动重试。",504); }
        catch (InterruptedException ex) { Thread.currentThread().interrupt(); throw new SimulationException("AI_INTERRUPTED","分析已中断，状态未改变。",503); }
        catch (java.io.IOException ex) {
            if (ex instanceof com.fasterxml.jackson.core.JsonProcessingException)
                throw new SimulationException("AI_INVALID_RESPONSE","模型未返回完整有效的 JSON，本次状态未提交。",502);
            throw new SimulationException("AI_UNREACHABLE","无法访问模型服务，请检查网络和 API 地址。",502);
        } catch (RuntimeException ex) { throw new SimulationException("AI_INVALID_RESPONSE","模型配置或返回格式无效，本次状态未提交。",502); }
    }
}
