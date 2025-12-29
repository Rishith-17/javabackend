package com.chatapp.service;

import com.chatapp.client.OpenRouterClient;
import com.chatapp.config.AppProperties;
import com.chatapp.dao.MemoryDao;
import com.chatapp.dao.MessageDao;
import com.chatapp.model.Memory;
import com.chatapp.model.Message;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class MemoryService {

    private final MemoryDao memoryDao;
    private final MessageDao messageDao;
    private final OpenRouterClient openRouterClient;
    private final SimilarityService similarityService;
    private final AppProperties appProperties;
    private final ObjectMapper objectMapper;

    public MemoryService(MemoryDao memoryDao, MessageDao messageDao, 
                         OpenRouterClient openRouterClient, SimilarityService similarityService,
                         AppProperties appProperties, ObjectMapper objectMapper) {
        this.memoryDao = memoryDao;
        this.messageDao = messageDao;
        this.openRouterClient = openRouterClient;
        this.similarityService = similarityService;
        this.appProperties = appProperties;
        this.objectMapper = objectMapper;
    }

    /**
     * Save a message with its embedding
     *
     * @param message The message to save
     * @return Saved memory
     */
    public Memory saveMessageWithEmbedding(Message message) {
        // Generate embedding for the message
        List<Double> embedding = openRouterClient.embeddings(message.getContent(), appProperties.getEmbeddingModel());

        // Save the message first
        Message savedMessage = messageDao.save(message);

        // Create and save memory
        Memory memory = new Memory();
        memory.setMessageId(savedMessage.getId().toString());
        try {
            memory.setEmbeddingJson(objectMapper.writeValueAsString(embedding));
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize embedding", e);
        }
        memory.setVectorDim(embedding.size());

        return memoryDao.save(memory);
    }

    /**
     * Find relevant memories based on input text
     *
     * @param inputText The input text to find relevant memories for
     * @return List of relevant memories with similarity scores
     */
    public List<RetrievedMemory> findRelevantMemories(String inputText) {
        // Generate embedding for input text
        List<Double> inputEmbedding = openRouterClient.embeddings(inputText, appProperties.getEmbeddingModel());

        // Get all memories with embeddings
        List<Memory> allMemories = memoryDao.findAll();

        // Calculate similarities and filter by threshold
        List<RetrievedMemory> scoredMemories = new ArrayList<>();

        for (Memory memory : allMemories) {
            try {
                List<Double> memoryEmbedding = objectMapper.readValue(memory.getEmbeddingJson(), new TypeReference<List<Double>>() {});
                double similarity = similarityService.cosineSimilarity(inputEmbedding, memoryEmbedding);
                
                if (similarity >= appProperties.getMemoryScoreThreshold()) {
                    RetrievedMemory retrievedMemory = new RetrievedMemory();
                    retrievedMemory.setId(memory.getId());
                    retrievedMemory.setMessageId(memory.getMessageId());
                    retrievedMemory.setScore(similarity);
                    
                    // Get the message content for preview
                    messageDao.findById(UUID.fromString(memory.getMessageId())).ifPresent(msg -> {
                        String content = msg.getContent();
                        if (content != null && content.length() > 120) {
                            retrievedMemory.setPreview(content.substring(0, 120) + "...");
                        } else {
                            retrievedMemory.setPreview(content);
                        }
                    });
                    
                    scoredMemories.add(retrievedMemory);
                }
            } catch (Exception e) {
                // Skip memories with invalid embeddings
            }
        }

        // Sort by similarity score (descending) and take top K
        return scoredMemories.stream()
                .sorted((m1, m2) -> Double.compare(m2.getScore(), m1.getScore()))
                .limit(appProperties.getTopK())
                .collect(Collectors.toList());
    }

    /**
     * Truncate memory snippet to maximum allowed characters
     *
     * @param content The content to truncate
     * @return Truncated content
     */
    public String truncateMemorySnippet(String content) {
        if (content == null) return null;
        if (content.length() <= appProperties.getMaxMemoryChars()) {
            return content;
        }
        return content.substring(0, appProperties.getMaxMemoryChars());
    }

    public static class RetrievedMemory {
        private int id;
        private String messageId;
        private double score;
        private String preview;

        // Getters and setters
        public int getId() { return id; }
        public void setId(int id) { this.id = id; }
        
        public String getMessageId() { return messageId; }
        public void setMessageId(String messageId) { this.messageId = messageId; }
        
        public double getScore() { return score; }
        public void setScore(double score) { this.score = score; }
        
        public String getPreview() { return preview; }
        public void setPreview(String preview) { this.preview = preview; }
    }
}