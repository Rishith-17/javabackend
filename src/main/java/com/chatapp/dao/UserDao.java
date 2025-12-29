package com.chatapp.dao;

import com.chatapp.model.User;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserDao {
    List<User> findAll();
    Optional<User> findById(UUID id);
    Optional<User> findByUsername(String username);
    User save(User user);
    void deleteById(UUID id);
}