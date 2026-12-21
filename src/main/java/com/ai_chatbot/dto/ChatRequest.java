package com.ai_chatbot.dto;

public record ChatRequest(
        String message,
        String conversationId
) {}