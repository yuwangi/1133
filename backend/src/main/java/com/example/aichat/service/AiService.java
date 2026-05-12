package com.example.aichat.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AiService {

    private static final Logger logger = LoggerFactory.getLogger(AiService.class);

    @Value("${openai.api-key}")
    private String apiKey;

    @Value("${openai.base-url}")
    private String baseUrl;

    private final WebClient webClient;
    private final ObjectMapper objectMapper;
    private final ChatCacheService chatCacheService;

    public AiService(WebClient.Builder webClientBuilder, ObjectMapper objectMapper, ChatCacheService chatCacheService) {
        this.webClient = webClientBuilder.build();
        this.objectMapper = objectMapper;
        this.chatCacheService = chatCacheService;
    }

    public Flux<String> generateStreamResponse(Long userId, String currentPrompt) {
        logger.info("Requesting OpenAI-compatible API. URL: {}", baseUrl);
        
        List<Map<String, String>> messages = new ArrayList<>(chatCacheService.getHistory(userId));
        messages.add(Map.of("role", "user", "content", currentPrompt));

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", "gpt-4o-mini");
        requestBody.put("messages", messages);
        requestBody.put("stream", true);

        return webClient.post()
                .uri(baseUrl)
                .header("Authorization", "Bearer " + apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(requestBody)
                .accept(MediaType.TEXT_EVENT_STREAM)
                .retrieve()
                .onStatus(status -> status.isError(), response -> 
                    response.bodyToMono(String.class)
                        .flatMap(errorBody -> {
                            logger.error("API Error Response: Status={}, Body={}", response.statusCode(), errorBody);
                            return Mono.error(new RuntimeException("API error: " + errorBody));
                        })
                )
                .bodyToFlux(String.class)
                .doOnNext(chunk -> logger.info("Received Raw Chunk: <{}>", chunk))
                .flatMap(chunk -> {
                    // Split chunk into lines and process each
                    String[] lines = chunk.split("\n");
                    return Flux.fromArray(lines)
                            .map(String::trim)
                            .filter(line -> !line.isEmpty())
                            .map(this::extractContentFromLine)
                            .filter(content -> !content.isEmpty());
                })
                .doOnError(e -> logger.error("Stream request failed", e))
                .doOnComplete(() -> {
                    logger.info("Stream processing finished");
                });
    }

    private String extractContentFromLine(String line) {
        try {
            if ("[DONE]".equals(line) || line.contains("[DONE]")) return "";

            // Find the start of JSON
            int jsonStart = line.indexOf('{');
            if (jsonStart == -1) return "";

            String jsonStr = line.substring(jsonStart);
            JsonNode root = objectMapper.readTree(jsonStr);
            
            JsonNode choices = root.path("choices");
            if (choices.isArray() && choices.size() > 0) {
                JsonNode delta = choices.get(0).path("delta");
                if (delta.has("content")) {
                    String content = delta.get("content").asText();
                    logger.debug("Extracted Content: {}", content);
                    return content;
                }
            }
        } catch (Exception e) {
            logger.warn("Failed to parse JSON line: {}", line);
        }
        return "";
    }
}
