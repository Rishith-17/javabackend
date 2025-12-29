package com.chatapp.dao;

import com.chatapp.model.Conversation;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ConversationDao {
    List<Conversation> findAll();
    List<Conversation> findByUserId(UUID userId);
    Optional<Conversation> findById(UUID id);
    Conversation save(Conversation conversation);
    void deleteById(UUID id);
}