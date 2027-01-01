
package com.ai_chatbot.service;

import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

@Service
public class ConversationHistoryService {

    private final Firestore firestore;

    public ConversationHistoryService(Firestore firestore) {
        this.firestore = firestore;
    }

    public List<Map<String, Object>> getMessages(String conversationId) {

        try {
            List<QueryDocumentSnapshot> documents = firestore
                    .collection("conversations")
                    .document(conversationId)
                    .collection("messages")
                    .orderBy("timestamp")
                    .get()
                    .get()
                    .getDocuments();

            List<Map<String, Object>> messages = new ArrayList<>();

            for (QueryDocumentSnapshot document : documents) {
                Map<String, Object> message = new HashMap<>();
                message.put("role", document.getString("role"));
                message.put("content", document.getString("content"));
                message.put("timestamp", document.getString("timestamp"));

                messages.add(message);
            }

            return messages;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("History retrieval interrupted", e);

        } catch (ExecutionException e) {
            throw new RuntimeException("Failed to retrieve conversation history", e);
        }
    }
}
