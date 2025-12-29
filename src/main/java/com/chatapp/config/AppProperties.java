package com.chatapp.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app")
public class AppProperties {
    private String openrouterApiKey = "";
    private String dbUrl = "jdbc:sqlite:memory.db";
    private String embeddingModel = "openai/text-embedding-3-small";
    private String chatModel = "openai/gpt-oss-20b:free";
    private double memoryScoreThreshold = 0.55;
    private String frontendApiBase = "http://localhost:8080";
    private int maxMemoryChars = 1000;
    private int topK = 5;
    
    // Getters
    public String getOpenrouterApiKey() {
        if (openrouterApiKey == null || openrouterApiKey.isEmpty()) {
            throw new IllegalStateException("OPENROUTER_API_KEY environment variable is required");
        }
        return openrouterApiKey;
    }
    
    public String getDbUrl() {
        return dbUrl;
    }
    
    public String getEmbeddingModel() {
        return embeddingModel;
    }
    
    public String getChatModel() {
        return chatModel;
    }
    
    public double getMemoryScoreThreshold() {
        return memoryScoreThreshold;
    }
    
    public int getTopK() {
        return topK;
    }
    
    public int getMaxMemoryChars() {
        return maxMemoryChars;
    }
    
    // Setters
    public void setOpenrouterApiKey(String openrouterApiKey) {
        this.openrouterApiKey = openrouterApiKey;
    }
    
    public void setDbUrl(String dbUrl) {
        this.dbUrl = dbUrl;
    }
    
    public void setEmbeddingModel(String embeddingModel) {
        this.embeddingModel = embeddingModel;
    }
    
    public void setChatModel(String chatModel) {
        this.chatModel = chatModel;
    }
    
    public void setMemoryScoreThreshold(double memoryScoreThreshold) {
        this.memoryScoreThreshold = memoryScoreThreshold;
    }
    
    public void setFrontendApiBase(String frontendApiBase) {
        this.frontendApiBase = frontendApiBase;
    }
    
    public void setMaxMemoryChars(int maxMemoryChars) {
        this.maxMemoryChars = maxMemoryChars;
    }
    
    public void setTopK(int topK) {
        this.topK = topK;
    }
}