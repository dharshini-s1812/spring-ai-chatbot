package com.ai_chatbot.controller;

import com.ai_chatbot.dto.ChatRequest;
import com.ai_chatbot.dto.ChatResponse;
import com.ai_chatbot.service.ChatService;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping("/chat")
    public ChatResponse chat(@Valid @RequestBody ChatRequest request) {

        String answer = chatService.chat(
                request.message(),
                request.conversationId()
        );

        return new ChatResponse(answer);
    }
}