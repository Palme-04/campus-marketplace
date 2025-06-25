package at.ac.tuwien.sepr.groupphase.backend.repository.impl;

import at.ac.tuwien.sepr.groupphase.backend.entity.ChatMessage;
import at.ac.tuwien.sepr.groupphase.backend.repository.ChatMessageJdbcDao;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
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
    public void save(ChatMessage msg) {
        Long chatId = findOrCreateChat(msg.getSenderId(), msg.getRecipientId(), msg.getArticleId());

        String sql = "INSERT INTO message (chat_id, sender_id, content, timestamp, type, offer_amount, stripe_url) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        jdbcTemplate.update(sql,
            chatId,
            msg.getSenderId(),
            msg.getContent(),
            Timestamp.valueOf(msg.getTimestamp()),
            msg.getType(),
            msg.getOfferAmount(),
            msg.getStripeUrl()
        );
    }


    @Override
    public List<ChatMessage> findMessages(Long user1Id, Long user2Id, Long articleId) {
        Long chatId = findChatId(user1Id, user2Id, articleId);
        if (chatId == null) {
            return List.of();
        }

        return jdbcTemplate.query("""
        SELECT sender_id, content, timestamp, type, offer_amount, stripe_url
        FROM message
        WHERE chat_id = ?
        ORDER BY timestamp ASC
    """, (rs, rowNum) -> {
            ChatMessage m = new ChatMessage();
            Long senderId = rs.getLong("sender_id");
            m.setSenderId(senderId);
            m.setRecipientId(user1Id.equals(senderId) ? user2Id : user1Id);
            m.setArticleId(articleId);
            return getChatMessage(rs, m);
            }, chatId);
    }


    public Long findOrCreateChat(Long user1, Long user2, Long articleId) {
        Long existing = findChatId(user1, user2, articleId);
        if (existing != null) {
            return existing;
        }

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement("""
                INSERT INTO chat (article_id, user1_id, user2_id)
                VALUES (?, ?, ?)
                """, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, articleId);
            ps.setLong(2, user1);
            ps.setLong(3, user2);
            return ps;
        }, keyHolder);
        return keyHolder.getKey().longValue();
    }

    private Long findChatId(Long user1, Long user2, Long articleId) {
        return jdbcTemplate.query("""
            SELECT id FROM chat
            WHERE article_id = ?
            AND ((user1_id = ? AND user2_id = ?) OR (user1_id = ? AND user2_id = ?))
        """, rs -> rs.next() ? rs.getLong("id") : null,
            articleId, user1, user2, user2, user1);
    }

    @Override
    public List<ChatMessage> findMessagesByChatId(Long chatId) {
        return jdbcTemplate.query("""
        SELECT sender_id, content, timestamp, type, offer_amount, stripe_url
        FROM message
        WHERE chat_id = ?
        ORDER BY timestamp ASC
    """, (rs, rowNum) -> {
            ChatMessage m = new ChatMessage();
            m.setSenderId(rs.getLong("sender_id"));
            return getChatMessage(rs, m);
            }, chatId);
    }

    static ChatMessage getChatMessage(ResultSet rs, ChatMessage m) throws SQLException {
        m.setContent(rs.getString("content"));
        m.setTimestamp(rs.getTimestamp("timestamp").toLocalDateTime());
        m.setType(rs.getString("type"));
        m.setOfferAmount(rs.getObject("offer_amount") != null ? rs.getDouble("offer_amount") : null);
        m.setStripeUrl(rs.getString("stripe_url"));
        return m;
    }

}
