package com.chatapp.dao;

import com.chatapp.model.Memory;
import java.util.List;
import java.util.Optional;

public interface MemoryDao {
    List<Memory> findAll();
    List<Memory> findLatest(int limit);
    Optional<Memory> findById(int id);
    Memory save(Memory memory);
    void deleteById(int id);
}