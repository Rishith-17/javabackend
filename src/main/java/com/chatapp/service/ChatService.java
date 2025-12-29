package com.chatapp.service;

import com.chatapp.client.OpenRouterClient;
import com.chatapp.config.AppProperties;
import com.chatapp.dao.ConversationDao;
import com.chatapp.dao.MessageDao;
import com.chatapp.dao.UserDao;
import com.chatapp.model.Conversation;
import com.chatapp.model.Message;
import com.chatapp.model.User;
import com.chatapp.service.MemoryService.RetrievedMemory;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ChatService {

    private final UserDao userDao;
    private final ConversationDao conversationDao;
    private final MessageDao messageDao;
    private final MemoryService memoryService;
    private final OpenRouterClient openRouterClient;
    private final AppProperties appProperties;

    public ChatService(UserDao userDao, ConversationDao conversationDao, MessageDao messageDao,
                       MemoryService memoryService, OpenRouterClient openRouterClient, AppProperties appProperties) {
        this.userDao = userDao;
        this.conversationDao = conversationDao;
        this.messageDao = messageDao;
        this.memoryService = memoryService;
        this.openRouterClient = openRouterClient;
        this.appProperties = appProperties;
    }

    /**
     * Process a chat message and generate a response
     *
     * @param userId         The user ID
     * @param conversationId The conversation ID (can be null for new conversation)
     * @param userInput      The user's input message
     * @return Chat response with conversation ID and assistant reply
     */
    public ChatResponse processChatMessage(String userId, String conversationId, String userInput) {
        // Validate user exists
        UUID userUUID = UUID.fromString(userId);
        User user = userDao.findById(userUUID)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        // Get or create conversation
        Conversation conversation;
        if (conversationId == null || conversationId.isEmpty()) {
            // Create new conversation
            conversation = new Conversation();
            conversation.setUserId(userUUID);
            conversation.setTitle(generateConversationTitle(userInput));
            conversation = conversationDao.save(conversation);
        } else {
            // Use existing conversation
            conversation = conversationDao.findById(UUID.fromString(conversationId))
                    .orElseThrow(() -> new RuntimeException("Conversation not found: " + conversationId));
        }

        // Save user message
        Message userMessage = new Message();
        userMessage.setConversationId(conversation.getId());
        userMessage.setRole("user");
        userMessage.setContent(userInput);
        messageDao.save(userMessage);

        // Generate embedding for user input and save with memory
        memoryService.saveMessageWithEmbedding(userMessage);

        // Retrieve relevant memories
        List<RetrievedMemory> relevantMemories = memoryService.findRelevantMemories(userInput);

        // Build messages payload for OpenRouter
        List<Map<String, String>> messages = new ArrayList<>();

        // Add system message
        Map<String, String> systemMessage = new HashMap<>();
        systemMessage.put("role", "system");
        systemMessage.put("content", "You are a helpful assistant. If memory is provided, use it to answer better.");
        messages.add(systemMessage);

        // Add memory context if available
        if (!relevantMemories.isEmpty()) {
            StringBuilder memoryContext = new StringBuilder("Previously remembered messages:\n---\n");
            for (RetrievedMemory memory : relevantMemories) {
                // Get the full message content
                messageDao.findById(UUID.fromString(memory.getMessageId())).ifPresent(msg -> {
                    memoryContext.append(msg.getContent()).append("\n---\n");
                });
            }

            Map<String, String> memoryMessage = new HashMap<>();
            memoryMessage.put("role", "system");
            memoryMessage.put("content", memoryContext.toString());
            messages.add(memoryMessage);
        }

        // Add conversation history (last 10 messages)
        List<Message> conversationHistory = messageDao.findByConversationId(conversation.getId());
        int startIndex = Math.max(0, conversationHistory.size() - 10);
        for (int i = startIndex; i < conversationHistory.size(); i++) {
            Message msg = conversationHistory.get(i);
            Map<String, String> historyMessage = new HashMap<>();
            historyMessage.put("role", msg.getRole());
            historyMessage.put("content", msg.getContent());
            messages.add(historyMessage);
        }

        // Call OpenRouter chat API
        String assistantReply = openRouterClient.chat(messages, appProperties.getChatModel());

        // Save assistant message
        Message assistantMessage = new Message();
        assistantMessage.setConversationId(conversation.getId());
        assistantMessage.setRole("assistant");
        assistantMessage.setContent(assistantReply);
        messageDao.save(assistantMessage);

        // Generate embedding for assistant reply and save with memory
        memoryService.saveMessageWithEmbedding(assistantMessage);

        // Prepare response
        ChatResponse response = new ChatResponse();
        response.setConversationId(conversation.getId().toString());
        response.setAssistantReply(assistantReply);
        response.setRetrievedMemories(relevantMemories);

        return response;
    }

    /**
     * Generate a conversation title from the first user input
     *
     * @param userInput The first user input
     * @return Generated title
     */
    private String generateConversationTitle(String userInput) {
        if (userInput.length() <= 30) {
            return userInput;
        }
        return userInput.substring(0, 30);
    }

    /**
     * Get conversations for a user
     *
     * @param userId The user ID
     * @return List of conversations
     */
    public List<ConversationSummary> getUserConversations(String userId) {
        UUID userUUID = UUID.fromString(userId);
        List<Conversation> conversations = conversationDao.findByUserId(userUUID);

        List<ConversationSummary> summaries = new ArrayList<>();
        for (Conversation conversation : conversations) {
            ConversationSummary summary = new ConversationSummary();
            summary.setId(conversation.getId().toString());
            summary.setTitle(conversation.getTitle());

            // Get last message preview
            List<Message> messages = messageDao.findByConversationId(conversation.getId());
            if (!messages.isEmpty()) {
                Message lastMessage = messages.get(messages.size() - 1);
                String content = lastMessage.getContent();
                if (content != null && content.length() > 50) {
                    summary.setLastMessagePreview(content.substring(0, 50) + "...");
                } else {
                    summary.setLastMessagePreview(content);
                }
                summary.setUpdatedAt(lastMessage.getCreatedAt());
            }

            summaries.add(summary);
        }

        return summaries;
    }

    /**
     * Get messages for a conversation
     *
     * @param conversationId The conversation ID
     * @return List of messages
     */
    public List<Message> getConversationMessages(String conversationId) {
        UUID conversationUUID = UUID.fromString(conversationId);
        return messageDao.findByConversationId(conversationUUID);
    }

    public static class ChatResponse {
        private String conversationId;
        private String assistantReply;
        private List<RetrievedMemory> retrievedMemories;

        // Getters and setters
        public String getConversationId() { return conversationId; }
        public void setConversationId(String conversationId) { this.conversationId = conversationId; }
        
        public String getAssistantReply() { return assistantReply; }
        public void setAssistantReply(String assistantReply) { this.assistantReply = assistantReply; }
        
        public List<RetrievedMemory> getRetrievedMemories() { return retrievedMemories; }
        public void setRetrievedMemories(List<RetrievedMemory> retrievedMemories) { this.retrievedMemories = retrievedMemories; }
    }

    public static class ConversationSummary {
        private String id;
        private String title;
        private String lastMessagePreview;
        private java.time.LocalDateTime updatedAt;

        // Getters and setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        
        public String getLastMessagePreview() { return lastMessagePreview; }
        public void setLastMessagePreview(String lastMessagePreview) { this.lastMessagePreview = lastMessagePreview; }
        
        public java.time.LocalDateTime getUpdatedAt() { return updatedAt; }
        public void setUpdatedAt(java.time.LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    }
}