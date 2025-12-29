package com.chatapp.dao;

import com.chatapp.model.Memory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class MemoryDaoImpl implements MemoryDao {

    private final JdbcTemplate jdbcTemplate;

    public MemoryDaoImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Memory> findAll() {
        String sql = "SELECT id, message_id, embedding_json, vector_dim, created_at FROM memories";
        return jdbcTemplate.query(sql, new MemoryRowMapper());
    }

    @Override
    public List<Memory> findLatest(int limit) {
        String sql = "SELECT id, message_id, embedding_json, vector_dim, created_at FROM memories ORDER BY created_at DESC LIMIT ?";
        return jdbcTemplate.query(sql, new MemoryRowMapper(), limit);
    }

    @Override
    public Optional<Memory> findById(int id) {
        String sql = "SELECT id, message_id, embedding_json, vector_dim, created_at FROM memories WHERE id = ?";
        List<Memory> memories = jdbcTemplate.query(sql, new MemoryRowMapper(), id);
        return memories.stream().findFirst();
    }

    @Override
    public Memory save(Memory memory) {
        String sql = "INSERT OR REPLACE INTO memories (id, message_id, embedding_json, vector_dim, created_at) VALUES (?, ?, ?, ?, ?)";
        if (memory.getId() == null) {
            // For SQLite AUTOINCREMENT, we don't specify the ID
            sql = "INSERT INTO memories (message_id, embedding_json, vector_dim, created_at) VALUES (?, ?, ?, ?)";
            if (memory.getCreatedAt() == null) {
                memory.setCreatedAt(LocalDateTime.now());
            }
            jdbcTemplate.update(sql,
                    memory.getMessageId(),
                    memory.getEmbeddingJson(),
                    memory.getVectorDim(),
                    memory.getCreatedAt().toString());
            
            // Get the generated ID
            Integer generatedId = jdbcTemplate.queryForObject("SELECT last_insert_rowid()", Integer.class);
            memory.setId(generatedId);
        } else {
            if (memory.getCreatedAt() == null) {
                memory.setCreatedAt(LocalDateTime.now());
            }
            jdbcTemplate.update(sql,
                    memory.getId(),
                    memory.getMessageId(),
                    memory.getEmbeddingJson(),
                    memory.getVectorDim(),
                    memory.getCreatedAt().toString());
        }
        return memory;
    }

    @Override
    public void deleteById(int id) {
        String sql = "DELETE FROM memories WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }

    private static class MemoryRowMapper implements RowMapper<Memory> {
        @Override
        public Memory mapRow(ResultSet rs, int rowNum) throws SQLException {
            Memory memory = new Memory();
            memory.setId(rs.getInt("id"));
            memory.setMessageId(rs.getString("message_id"));
            memory.setEmbeddingJson(rs.getString("embedding_json"));
            memory.setVectorDim(rs.getInt("vector_dim"));
            memory.setCreatedAt(LocalDateTime.parse(rs.getString("created_at")));
            return memory;
        }
    }
}