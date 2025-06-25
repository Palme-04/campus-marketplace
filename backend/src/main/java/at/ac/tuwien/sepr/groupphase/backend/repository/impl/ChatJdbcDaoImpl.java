package at.ac.tuwien.sepr.groupphase.backend.repository.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ChatInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ChatOverviewDto;
import at.ac.tuwien.sepr.groupphase.backend.repository.ChatJdbcDao;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class ChatJdbcDaoImpl implements ChatJdbcDao {

    private final JdbcTemplate jdbc;

    public ChatJdbcDaoImpl(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<ChatOverviewDto> findChatsForUser(Long userId) {
        return jdbc.query("""
            SELECT c.id AS chat_id,
                   a.id AS article_id,
                   a.title AS article_title,
                   u.id AS partner_id,
                   u.username AS partner_username
            FROM chat c
            JOIN article a ON c.article_id = a.id
            JOIN app_user u ON (CASE WHEN c.user1_id = ? THEN c.user2_id ELSE c.user1_id END) = u.id
            WHERE c.user1_id = ? OR c.user2_id = ?
        """, (rs, i) -> new ChatOverviewDto(
            rs.getLong("chat_id"),
            rs.getLong("article_id"),
            rs.getString("article_title"),
            rs.getLong("partner_id"),
            rs.getString("partner_username")
        ), userId, userId, userId);
    }

    @Override
    public boolean isParticipantInChat(Long userId, Long chatId) {
        return jdbc.queryForObject("""
        SELECT COUNT(*) FROM chat
        WHERE id = ? AND (user1_id = ? OR user2_id = ?)
    """, Integer.class, chatId, userId, userId) > 0;
    }

    @Override
    public Optional<ChatInfoDto> findChatInfo(Long chatId) {
        return jdbc.query("""
        SELECT c.article_id, a.price, c.user1_id, c.user2_id, a.seller_id
        FROM chat c
        JOIN article a ON c.article_id = a.id
        WHERE c.id = ?
    """, rs -> {
            if (rs.next()) {
                Long articleId = rs.getLong("article_id");
                Double price = rs.getDouble("price");
                Long user1 = rs.getLong("user1_id");
                Long user2 = rs.getLong("user2_id");
                Long sellerId = rs.getLong("seller_id");
                Long buyerId = user1.equals(sellerId) ? user2 : user1;
                return Optional.of(new ChatInfoDto(articleId, price, sellerId, buyerId));
            }
            return Optional.empty();
            }, chatId);
    }


}

