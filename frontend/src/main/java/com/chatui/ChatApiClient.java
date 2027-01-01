
package com.chatui;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

public class ChatApiClient {

    private static final String BASE_URL = "http://localhost:8080";

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public ChatApiClient() {
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = new ObjectMapper();
    }

    // Send message to Spring Boot
    public ChatResult sendMessage(String message, String conversationId)
            throws Exception {

        String requestBody = objectMapper.writeValueAsString(
                new ChatRequest(message, conversationId)
        );

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/api/chat"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new RuntimeException("Chat API failed: " + response.body());
        }

        JsonNode json = objectMapper.readTree(response.body());

        return new ChatResult(
                json.get("answer").asText(),
                json.get("conversationId").asText()
        );
    }

    // Retrieve conversation history
    public List<ChatMessage> getHistory(String conversationId)
            throws Exception {

        String encodedId = java.net.URLEncoder
                .encode(conversationId, java.nio.charset.StandardCharsets.UTF_8);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(
                        BASE_URL + "/api/conversations/" + encodedId + "/messages"
                ))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new RuntimeException("History API failed: " + response.body());
        }

        JsonNode json = objectMapper.readTree(response.body());

        List<ChatMessage> history = new ArrayList<>();

        for (JsonNode item : json) {
            history.add(new ChatMessage(
                    item.get("role").asText(),
                    item.get("content").asText()
            ));
        }

        return history;
    }

    public record ChatRequest(String message, String conversationId) {}

    public record ChatResult(String answer, String conversationId) {}

    public record ChatMessage(String role, String content) {}
}
