package at.ac.tuwien.sepr.groupphase.backend.repository.impl;

import at.ac.tuwien.sepr.groupphase.backend.entity.ChatMessage;
import at.ac.tuwien.sepr.groupphase.backend.repository.ChatMessageJdbcDao;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;

@Repository
public class ChatMessageJdbcDaoImpl implements ChatMessageJdbcDao {

    private final JdbcTemplate jdbcTemplate;

    public ChatMessageJdbcDaoImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void save(ChatMessage message) {
        // find or create chat_id
        Long chatId = findOrCreateChat(message.getSenderId(), message.getRecipientId(), message.getArticleId());

        jdbcTemplate.update("""
            INSERT INTO message (chat_id, sender_id, content, timestamp)
            VALUES (?, ?, ?, ?)
            """, chatId, message.getSenderId(), message.getContent(), Timestamp.valueOf(message.getTimestamp()));
    }

    @Override
    public List<ChatMessage> findMessages(Long user1Id, Long user2Id, Long articleId) {
        Long chatId = findChatId(user1Id, user2Id, articleId);
        if (chatId == null) {
            return List.of();
        }

        return jdbcTemplate.query("""
            SELECT sender_id, content, timestamp FROM message
            WHERE chat_id = ?
            ORDER BY timestamp ASC
        """, (rs, rowNum) -> {
            ChatMessage m = new ChatMessage();
            m.setSenderId(rs.getLong("sender_id"));
            m.setRecipientId(user1Id.equals(rs.getLong("sender_id")) ? user2Id : user1Id);
            m.setArticleId(articleId);
            m.setContent(rs.getString("content"));
            m.setTimestamp(rs.getTimestamp("timestamp").toLocalDateTime());
            return m;
        }, chatId);
    }

    private Long findChatId(Long user1, Long user2, Long articleId) {
        return jdbcTemplate.query("""
            SELECT id FROM chat
            WHERE article_id = ?
            AND ((user1_id = ? AND user2_id = ?) OR (user1_id = ? AND user2_id = ?))
        """, rs -> rs.next() ? rs.getLong("id") : null,
            articleId, user1, user2, user2, user1);
    }

    private Long findOrCreateChat(Long sender, Long recipient, Long articleId) {
        Long existing = findChatId(sender, recipient, articleId);
        if (existing != null) {
            return existing;
        }

        // insert and return new ID
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement("""
                INSERT INTO chat (article_id, user1_id, user2_id)
                VALUES (?, ?, ?)
                """, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, articleId);
            ps.setLong(2, sender);
            ps.setLong(3, recipient);
            return ps;
        }, keyHolder);
        return keyHolder.getKey().longValue();
    }
}
