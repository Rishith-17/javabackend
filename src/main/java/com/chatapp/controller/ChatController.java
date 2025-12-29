package com.chatapp.controller;

import com.chatapp.service.ChatService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/chat")
@CrossOrigin(origins = "*")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping
    public ResponseEntity<ChatService.ChatResponse> processChat(
            @RequestBody ChatRequest request) {
        ChatService.ChatResponse response = chatService.processChatMessage(
                request.getUserId(),
                request.getConversationId(),
                request.getUserInput()
        );
        return ResponseEntity.ok(response);
    }

    public static class ChatRequest {
        private String userId;
        private String conversationId;
        private String userInput;

        // Getters and setters
        public String getUserId() { return userId; }
        public void setUserId(String userId) { this.userId = userId; }
        
        public String getConversationId() { return conversationId; }
        public void setConversationId(String conversationId) { this.conversationId = conversationId; }
        
        public String getUserInput() { return userInput; }
        public void setUserInput(String userInput) { this.userInput = userInput; }
    }
}