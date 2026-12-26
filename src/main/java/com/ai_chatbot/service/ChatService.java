
package com.ai_chatbot.service;

import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.CollectionReference;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

@Service
public class ChatService {

    private final ChatClient chatClient;
    private final Firestore firestore;

    public ChatService(
            ChatClient.Builder builder,
            SessionService sessionService,
            Firestore firestore
    ) {
        this.chatClient = builder
                .defaultAdvisors(
                        SessionAdvisors.builder(sessionService).build()
                )
                .build();

        this.firestore = firestore;
    }

    public String chat(String message, String conversationId) {

        // Generate AI response using existing session memory
        String response = chatClient.prompt()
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

        // Save both messages in Firestore
        saveMessage(conversationId, "user", message);
        saveMessage(conversationId, "assistant", response);

        return response;
    }

    private void saveMessage(
            String conversationId,
            String role,
            String content
    ) {

        CollectionReference messages = firestore
                .collection("conversations")
                .document(conversationId)
                .collection("messages");

        Map<String, Object> data = new HashMap<>();
        data.put("messageId", UUID.randomUUID().toString());
        data.put("role", role);
        data.put("content", content);
        data.put("timestamp", Instant.now().toString());

        try {
            messages.add(data).get();

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Firestore save interrupted", e);

        } catch (ExecutionException e) {
            throw new RuntimeException("Failed to save message", e);
        }
    }
}
