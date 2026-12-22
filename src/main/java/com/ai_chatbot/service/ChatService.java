
package com.ai_chatbot.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.stereotype.Service;

@Service
public class ChatService {

    private final ChatClient chatClient;

    public ChatService(
            ChatClient.Builder builder,
            SessionService sessionService
    ) {
        this.chatClient = builder
                .defaultAdvisors(
                        SessionAdvisors.builder(sessionService).build()
                )
                .build();
    }

    public String chat(String message, String conversationId) {

        return chatClient.prompt()
                .system("""
        You are a helpful, intelligent and versatile AI assistant.

        Follow these guidelines:
        1. Answer questions across different domains.
        2. Explain complex concepts in simple language.
        3. Provide code examples when programming questions are asked.
        4. Break down difficult problems into smaller steps.
        5. Give practical examples whenever useful.
        6. Be accurate, clear and concise.
        7. Ask for clarification when a question is ambiguous.
        8. Adapt your explanation to the user's knowledge level.
        """)
                .user(message)
                .advisors(SessionAdvisors.session(conversationId))
                .call()
                .content();
    }
}
