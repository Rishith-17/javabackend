package com.chatapp.dao;

import com.chatapp.model.Message;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MessageDao {
    List<Message> findAll();
    List<Message> findByConversationId(UUID conversationId);
    Optional<Message> findById(UUID id);
    Message save(Message message);
    void deleteById(UUID id);
}