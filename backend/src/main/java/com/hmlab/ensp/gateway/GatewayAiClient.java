package com.hmlab.ensp.gateway;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hmlab.ensp.gateway.GatewayTypes.ChatMessage;
import com.hmlab.ensp.simulation.AiProperties;
import com.hmlab.ensp.simulation.SimulationException;
import org.springframework.stereotype.Component;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 基于 OpenAI 兼容 /chat/completions 的多轮纯文本对话客户端，供 gateway 使用。
 * 复用 simulation 包的 AiProperties 配置源；不启用 JSON 模式，回显以拟真文本返回。
 */
@Component
public class GatewayAiClient implements GatewayModel {
    private final AiProperties properties;
    private final ObjectMapper mapper;
    private final HttpClient http;

    public GatewayAiClient(AiProperties properties, ObjectMapper mapper) {
        this.properties = properties;
        this.mapper = mapper;
        this.http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10))
            .followRedirects(HttpClient.Redirect.NEVER).build();
    }

    private static boolean present(String s) { return s != null && !s.isBlank(); }

    @Override public boolean configured() {
        return present(properties.baseUrl()) && present(properties.model()) && present(properties.apiKey());
    }
    @Override public String model() { return properties.model() == null ? "" : properties.model(); }

    /** 校验并返回 /chat/completions 端点：必须 HTTPS（本地回环允许 HTTP），无 user-info/query/fragment。 */
    private URI resolveEndpoint() {
        URI endpoint = URI.create(properties.baseUrl().replaceAll("/+$", "") + "/chat/completions");
        boolean local = "127.0.0.1".equals(endpoint.getHost()) || "localhost".equals(endpoint.getHost());
        if (!("https".equals(endpoint.getScheme()) || (local && "http".equals(endpoint.getScheme())))
            || endpoint.getUserInfo() != null || endpoint.getQuery() != null || endpoint.getFragment() != null)
            throw new SimulationException("AI_ENDPOINT_INVALID", "模型地址必须为 HTTPS API 基础地址；本地测试可用 HTTP。", 503);
        return endpoint;
    }

    private static SimulationException upstreamError(int status) {
        String hint = switch (status) {
            case 401, 403 -> "模型认证失败，请检查本地 API Key 和服务权限。";
            case 429 -> "模型服务限流或额度不足，请稍后重试。";
            default -> "模型请求失败（HTTP " + status + "），请检查地址与模型配置。";
        };
        return new SimulationException("AI_UPSTREAM_ERROR", hint, 502);
    }

    /** 上游返回体是否表明上下文超限（不同 OpenAI 兼容服务措辞不一）。 */
    private static boolean isContextOverflow(String body) {
        if (body == null || body.isBlank()) return false;
        String lower = body.toLowerCase(java.util.Locale.ROOT);
        return lower.contains("context length")
            || lower.contains("maximum context")
            || lower.contains("context window")
            || lower.contains("too many tokens")
            || lower.contains("prompt is too long")
            || lower.contains("reduce the length");
    }

    private static SimulationException contextOverflowError() {
        return new SimulationException("CONTEXT_OVERFLOW", "模型上下文超出窗口上限，已尝试压缩后重试。", 413);
    }

    private java.net.http.HttpRequest buildRequest(URI endpoint, String system, List<ChatMessage> history, boolean stream)
        throws com.fasterxml.jackson.core.JsonProcessingException {
        var messages = new ArrayList<Map<String, String>>();
        messages.add(Map.of("role", "system", "content", system));
        for (ChatMessage m : history) messages.add(Map.of("role", m.role(), "content", m.content()));
        var requestBody = Map.of("model", properties.model(), "stream", stream, "messages", messages);
        var builder = HttpRequest.newBuilder(endpoint).timeout(Duration.ofSeconds(properties.timeoutSeconds()))
            .header("Content-Type", "application/json").header("Authorization", "Bearer " + properties.apiKey());
        if (stream) builder.header("Accept", "text/event-stream");
        return builder.POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(requestBody), StandardCharsets.UTF_8)).build();
    }

    @Override public String reply(String system, List<ChatMessage> history) {
        if (!configured()) throw new SimulationException("AI_NOT_CONFIGURED", "请先在后端配置 AI_BASE_URL、AI_MODEL、AI_API_KEY，再重启服务。", 503);
        try {
            URI endpoint = resolveEndpoint();
            var request = buildRequest(endpoint, system, history, false);
            var response = http.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                if (isContextOverflow(response.body())) throw contextOverflowError();
                throw upstreamError(response.statusCode());
            }
            if (response.body().length() > 400000) throw new IllegalArgumentException("oversized response");
            var root = mapper.readTree(response.body());
            var choice = root.path("choices").path(0);
            if (!"stop".equals(choice.path("finish_reason").asText()))
                throw new SimulationException("AI_INCOMPLETE", "模型响应未正常结束，请重试。", 502);
            var content = choice.path("message").path("content");
            if (!content.isTextual()) throw new SimulationException("AI_INVALID_RESPONSE", "模型未返回有效文本。", 502);
            return content.textValue();
        } catch (SimulationException ex) { throw ex; }
        catch (java.net.http.HttpTimeoutException ex) { throw new SimulationException("AI_TIMEOUT", "模型响应超时，不会自动重试。", 504); }
        catch (InterruptedException ex) { Thread.currentThread().interrupt(); throw new SimulationException("AI_INTERRUPTED", "分析已中断。", 503); }
        catch (java.io.IOException ex) { throw new SimulationException("AI_UNREACHABLE", "无法访问模型服务，请检查网络和 API 地址。", 502); }
        catch (RuntimeException ex) { throw new SimulationException("AI_INVALID_RESPONSE", "模型配置或返回格式无效。", 502); }
    }

    /**
     * 流式调用：以 stream=true 请求，逐行解析 OpenAI 兼容 SSE（data: {...}），
     * 把 choices[0].delta.content 增量回调 onDelta；遇 data: [DONE] 正常结束，否则视为不完整。
     */
    @Override public void replyStream(String system, List<ChatMessage> history, java.util.function.Consumer<String> onDelta) {
        if (!configured()) throw new SimulationException("AI_NOT_CONFIGURED", "请先在后端配置 AI_BASE_URL、AI_MODEL、AI_API_KEY，再重启服务。", 503);
        try {
            URI endpoint = resolveEndpoint();
            var request = buildRequest(endpoint, system, history, true);
            var response = http.send(request, HttpResponse.BodyHandlers.ofLines());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                String body = response.body().limit(50)
                    .collect(java.util.stream.Collectors.joining("\n"));
                if (isContextOverflow(body)) throw contextOverflowError();
                throw upstreamError(response.statusCode());
            }
            boolean done = false;
            var it = response.body().iterator();
            while (it.hasNext()) {
                String line = it.next();
                if (line == null) continue;
                line = line.trim();
                if (!line.startsWith("data:")) continue;
                String payload = line.substring("data:".length()).trim();
                if (payload.isEmpty()) continue;
                if ("[DONE]".equals(payload)) { done = true; break; }
                var root = mapper.readTree(payload);
                var delta = root.path("choices").path(0).path("delta").path("content");
                if (delta.isTextual() && !delta.textValue().isEmpty()) onDelta.accept(delta.textValue());
            }
            if (!done) throw new SimulationException("AI_INCOMPLETE", "模型流式响应未正常结束，请重试。", 502);
        } catch (SimulationException ex) { throw ex; }
        catch (java.net.http.HttpTimeoutException ex) { throw new SimulationException("AI_TIMEOUT", "模型响应超时，不会自动重试。", 504); }
        catch (InterruptedException ex) { Thread.currentThread().interrupt(); throw new SimulationException("AI_INTERRUPTED", "分析已中断。", 503); }
        catch (java.io.IOException ex) { throw new SimulationException("AI_UNREACHABLE", "无法访问模型服务，请检查网络和 API 地址。", 502); }
        catch (RuntimeException ex) { throw new SimulationException("AI_INVALID_RESPONSE", "模型配置或返回格式无效。", 502); }
    }
}
