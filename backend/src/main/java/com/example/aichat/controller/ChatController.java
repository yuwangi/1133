package com.example.aichat.controller;

import com.example.aichat.model.ChatMessage;
import com.example.aichat.repository.ChatMessageRepository;
import com.example.aichat.service.AiService;
import com.example.aichat.service.ChatCacheService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    @Autowired
    private AiService aiService;

    @Autowired
    private ChatCacheService chatCacheService;

    @GetMapping("/history/{userId}")
    public List<ChatMessage> getHistory(@PathVariable Long userId) {
        return chatMessageRepository.findByUserIdOrderByCreatedAtAsc(userId);
    }

    @PostMapping(value = "/stream")
    public SseEmitter streamChat(@RequestBody ChatMessage message) {
        SseEmitter emitter = new SseEmitter(120_000L); // 2 minute timeout
        final StringBuilder fullResponse = new StringBuilder();
        Long userId = message.getUserId();

        aiService.generateStreamResponse(userId, message.getUserMessage())
                .doOnNext(content -> {
                    try {
                        fullResponse.append(content);
                        emitter.send(SseEmitter.event()
                                .name("message")
                                .data(content));
                    } catch (IOException e) {
                        emitter.completeWithError(e);
                    }
                })
                .doOnError(e -> {
                    emitter.completeWithError(e);
                })
                .doOnComplete(() -> {
                    try {
                        // Save to DB
                        message.setAiResponse(fullResponse.toString());
                        chatMessageRepository.save(message);
                        
                        // Save to Redis history
                        chatCacheService.pushHistory(userId, "user", message.getUserMessage());
                        chatCacheService.pushHistory(userId, "assistant", fullResponse.toString());
                        
                        emitter.send(SseEmitter.event().name("done").data("[DONE]"));
                        emitter.complete();
                    } catch (IOException e) {
                        emitter.completeWithError(e);
                    }
                })
                .subscribe();

        return emitter;
    }
}
