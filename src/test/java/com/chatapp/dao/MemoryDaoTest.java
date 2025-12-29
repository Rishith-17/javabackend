package com.chatapp.dao;

import com.chatapp.model.Memory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.jdbc.Sql;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Sql(scripts = {"/schema.sql", "/seed.sql"})
public class MemoryDaoTest {

    @Autowired
    private MemoryDao memoryDao;

    @Test
    public void testFindAll() {
        List<Memory> memories = memoryDao.findAll();
        assertNotNull(memories);
        // Should be empty initially as seed.sql doesn't insert memories
        assertEquals(0, memories.size());
    }

    @Test
    public void testSaveAndFindById() {
        Memory memory = new Memory();
        memory.setMessageId("test-message-id");
        memory.setEmbeddingJson("[0.1, 0.2, 0.3]");
        memory.setVectorDim(3);
        
        Memory savedMemory = memoryDao.save(memory);
        assertNotNull(savedMemory.getId());
        
        Optional<Memory> foundMemory = memoryDao.findById(savedMemory.getId());
        assertTrue(foundMemory.isPresent());
        assertEquals(savedMemory.getId(), foundMemory.get().getId());
        assertEquals("test-message-id", foundMemory.get().getMessageId());
        assertEquals("[0.1, 0.2, 0.3]", foundMemory.get().getEmbeddingJson());
    }

    @Test
    public void testDeleteById() {
        Memory memory = new Memory();
        memory.setMessageId("test-message-id-2");
        memory.setEmbeddingJson("[0.4, 0.5, 0.6]");
        memory.setVectorDim(3);
        
        Memory savedMemory = memoryDao.save(memory);
        int id = savedMemory.getId();
        
        memoryDao.deleteById(id);
        
        Optional<Memory> foundMemory = memoryDao.findById(id);
        assertFalse(foundMemory.isPresent());
    }
}