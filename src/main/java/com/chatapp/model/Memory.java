package com.chatapp.model;

import java.time.LocalDateTime;

public class Memory {
    private Integer id;
    private String messageId;
    private String embeddingJson;
    private Integer vectorDim;
    private LocalDateTime createdAt;

    // Getters
    public Integer getId() {
        return id;
    }

    public String getMessageId() {
        return messageId;
    }

    public String getEmbeddingJson() {
        return embeddingJson;
    }

    public Integer getVectorDim() {
        return vectorDim;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // Setters
    public void setId(Integer id) {
        this.id = id;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public void setEmbeddingJson(String embeddingJson) {
        this.embeddingJson = embeddingJson;
    }

    public void setVectorDim(Integer vectorDim) {
        this.vectorDim = vectorDim;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}