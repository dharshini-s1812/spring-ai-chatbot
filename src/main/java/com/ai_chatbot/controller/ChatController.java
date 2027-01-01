
package com.ai_chatbot.controller;

import com.ai_chatbot.dto.ChatRequest;
import com.ai_chatbot.dto.ChatResponse;
import com.ai_chatbot.service.ChatService;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping("/chat")
    public ChatResponse chat(@Valid @RequestBody ChatRequest request) {

        String conversationId = request.conversationId();

        if (conversationId == null || conversationId.isBlank()) {
            conversationId = UUID.randomUUID().toString();
        }

        String answer = chatService.chat(
                request.message(),
                conversationId
        );

        return new ChatResponse(answer, conversationId);
    }
}
