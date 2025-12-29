package com.chatapp.dao;

import com.chatapp.model.Message;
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
public class MessageDaoImpl implements MessageDao {

    private final JdbcTemplate jdbcTemplate;

    public MessageDaoImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Message> findAll() {
        String sql = "SELECT id, conversation_id, role, content, created_at FROM messages";
        return jdbcTemplate.query(sql, new MessageRowMapper());
    }

    @Override
    public List<Message> findByConversationId(UUID conversationId) {
        String sql = "SELECT id, conversation_id, role, content, created_at FROM messages WHERE conversation_id = ? ORDER BY created_at ASC";
        return jdbcTemplate.query(sql, new MessageRowMapper(), conversationId.toString());
    }

    @Override
    public Optional<Message> findById(UUID id) {
        String sql = "SELECT id, conversation_id, role, content, created_at FROM messages WHERE id = ?";
        List<Message> messages = jdbcTemplate.query(sql, new MessageRowMapper(), id.toString());
        return messages.stream().findFirst();
    }

    @Override
    public Message save(Message message) {
        String sql = "INSERT OR REPLACE INTO messages (id, conversation_id, role, content, created_at) VALUES (?, ?, ?, ?, ?)";
        if (message.getId() == null) {
            message.setId(UUID.randomUUID());
        }
        if (message.getCreatedAt() == null) {
            message.setCreatedAt(LocalDateTime.now());
        }
        jdbcTemplate.update(sql,
                message.getId().toString(),
                message.getConversationId().toString(),
                message.getRole(),
                message.getContent(),
                message.getCreatedAt().toString());
        return message;
    }

    @Override
    public void deleteById(UUID id) {
        String sql = "DELETE FROM messages WHERE id = ?";
        jdbcTemplate.update(sql, id.toString());
    }

    private static class MessageRowMapper implements RowMapper<Message> {
        @Override
        public Message mapRow(ResultSet rs, int rowNum) throws SQLException {
            Message message = new Message();
            message.setId(UUID.fromString(rs.getString("id")));
            message.setConversationId(UUID.fromString(rs.getString("conversation_id")));
            message.setRole(rs.getString("role"));
            message.setContent(rs.getString("content"));
            message.setCreatedAt(LocalDateTime.parse(rs.getString("created_at")));
            return message;
        }
    }
}