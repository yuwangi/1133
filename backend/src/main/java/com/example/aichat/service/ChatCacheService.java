package com.example.aichat.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class ChatCacheService {

    private static final String HISTORY_PREFIX = "chat:history:";
    private static final long HISTORY_TTL_MINUTES = 30;

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public ChatCacheService(StringRedisTemplate redisTemplate, ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    public void pushHistory(Long userId, String role, String content) {
        String key = HISTORY_PREFIX + userId;
        try {
            String messageJson = objectMapper.writeValueAsString(Map.of("role", role, "content", content));
            redisTemplate.opsForList().rightPush(key, messageJson);
            redisTemplate.expire(key, HISTORY_TTL_MINUTES, TimeUnit.MINUTES);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize chat message", e);
        }
    }

    public List<Map<String, String>> getHistory(Long userId) {
        String key = HISTORY_PREFIX + userId;
        List<String> messages = redisTemplate.opsForList().range(key, 0, -1);
        if (messages == null) return new ArrayList<>();

        return messages.stream()
                .map(msg -> {
                    try {
                        return (Map<String, String>) objectMapper.readValue(msg, Map.class);
                    } catch (JsonProcessingException e) {
                        return null;
                    }
                })
                .filter(msg -> msg != null)
                .collect(Collectors.toList());
    }

    public void clearHistory(Long userId) {
        redisTemplate.delete(HISTORY_PREFIX + userId);
    }
}
