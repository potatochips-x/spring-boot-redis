package com.zzyl.aiagent.service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zzyl.aiagent.config.DifyProperties;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

/**
 * Dify 应用 API 客户端（Chat / Agent 均使用 /v1/chat-messages）
 */
@Service
public class DifyClient {

    private static final ParameterizedTypeReference<ServerSentEvent<String>> SSE_TYPE =
            new ParameterizedTypeReference<>() {};

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final WebClient webClient;
    private final DifyProperties properties;

    public DifyClient(DifyProperties properties) {
        this.properties = properties;
        String key = properties.getApiKey() == null ? "" : properties.getApiKey();
        this.webClient = WebClient.builder()
                .baseUrl(properties.getBaseUrl())
                .defaultHeader("Authorization", "Bearer " + key)
                .build();
    }

    public DifyProperties getProperties() {
        return properties;
    }

    /**
     * 流式对话
     *
     * @param query          用户问题
     * @param user           Dify 侧的用户标识（这里用会话 id）
     * @param conversationId Dify 会话 id，首次为空
     */
    public Flux<DifyChunk> stream(String query, String user, String conversationId) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("inputs", Map.of());
        body.put("query", query);
        body.put("response_mode", "streaming");
        body.put("user", user);
        if (StringUtils.hasText(conversationId)) {
            body.put("conversation_id", conversationId);
        }

        return webClient.post()
                .uri("/v1/chat-messages")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.TEXT_EVENT_STREAM)
                .bodyValue(body)
                .retrieve()
                .bodyToFlux(SSE_TYPE)
                .map(ServerSentEvent::data)
                .filter(Objects::nonNull)
                .map(this::parse)
                .filter(Objects::nonNull);
    }

    private DifyChunk parse(String data) {
        try {
            JsonNode node = objectMapper.readTree(data);
            return new DifyChunk(
                    node.path("event").asText(""),
                    node.path("answer").asText(""),
                    node.path("conversation_id").asText(""),
                    node.path("message").asText(""));
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Dify 流式事件
     *
     * @param event          message / agent_message / message_end / error ...
     * @param answer         增量回答
     * @param conversationId Dify 会话 id
     * @param message        错误信息等
     */
    public record DifyChunk(String event, String answer, String conversationId, String message) {
    }
}
