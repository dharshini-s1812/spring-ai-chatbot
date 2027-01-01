
package com.ai_chatbot.controller;

import com.ai_chatbot.service.ConversationHistoryService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/conversations")
public class ConversationHistoryController {

    private final ConversationHistoryService historyService;

    public ConversationHistoryController(
            ConversationHistoryService historyService) {
        this.historyService = historyService;
    }

    @GetMapping("/{conversationId}/messages")
    public List<Map<String, Object>> getMessages(
            @PathVariable String conversationId) {

        return historyService.getMessages(conversationId);
    }
}
