package com.chatapp.dao;

import com.chatapp.model.Conversation;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class ConversationDaoImpl implements ConversationDao {

    private final JdbcTemplate jdbcTemplate;

    public ConversationDaoImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Conversation> findAll() {
        String sql = "SELECT id, user_id, title, created_at FROM conversations";
        return jdbcTemplate.query(sql, new ConversationRowMapper());
    }

    @Override
    public List<Conversation> findByUserId(UUID userId) {
        String sql = "SELECT id, user_id, title, created_at FROM conversations WHERE user_id = ? ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, new ConversationRowMapper(), userId.toString());
    }

    @Override
    public Optional<Conversation> findById(UUID id) {
        String sql = "SELECT id, user_id, title, created_at FROM conversations WHERE id = ?";
        List<Conversation> conversations = jdbcTemplate.query(sql, new ConversationRowMapper(), id.toString());
        return conversations.stream().findFirst();
    }

    @Override
    public Conversation save(Conversation conversation) {
        String sql = "INSERT OR REPLACE INTO conversations (id, user_id, title, created_at) VALUES (?, ?, ?, ?)";
        if (conversation.getId() == null) {
            conversation.setId(UUID.randomUUID());
        }
        if (conversation.getCreatedAt() == null) {
            conversation.setCreatedAt(LocalDateTime.now());
        }
        jdbcTemplate.update(sql,
                conversation.getId().toString(),
                conversation.getUserId().toString(),
                conversation.getTitle(),
                conversation.getCreatedAt().toString());
        return conversation;
    }

    @Override
    public void deleteById(UUID id) {
        String sql = "DELETE FROM conversations WHERE id = ?";
        jdbcTemplate.update(sql, id.toString());
    }

    private static class ConversationRowMapper implements RowMapper<Conversation> {
        @Override
        public Conversation mapRow(ResultSet rs, int rowNum) throws SQLException {
            Conversation conversation = new Conversation();
            conversation.setId(UUID.fromString(rs.getString("id")));
            conversation.setUserId(UUID.fromString(rs.getString("user_id")));
            conversation.setTitle(rs.getString("title"));
            conversation.setCreatedAt(LocalDateTime.parse(rs.getString("created_at")));
            return conversation;
        }
    }
}