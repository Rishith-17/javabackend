package com.chatapp.controller;

import com.chatapp.dao.MemoryDao;
import com.chatapp.model.Memory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/memories")
@CrossOrigin(origins = "*")
public class MemoryController {

    private final MemoryDao memoryDao;

    public MemoryController(MemoryDao memoryDao) {
        this.memoryDao = memoryDao;
    }

    @GetMapping
    public ResponseEntity<List<Memory>> getMemories(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "50") int pageSize) {
        // Simple pagination implementation
        int offset = (page - 1) * pageSize;
        // Note: This is a simplified implementation. In production, you'd want proper SQL pagination.
        List<Memory> allMemories = memoryDao.findAll();
        int toIndex = Math.min(offset + pageSize, allMemories.size());
        List<Memory> paginatedMemories = allMemories.subList(offset, toIndex);
        return ResponseEntity.ok(paginatedMemories);
    }
}