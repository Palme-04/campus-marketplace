package at.ac.tuwien.sepr.groupphase.backend.repository.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArticleJdbcDao;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public class ArticleJdbcDaoImpl implements ArticleJdbcDao {

    private final JdbcTemplate jdbcTemplate;

    public ArticleJdbcDaoImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public int create(ArticleCreateDto dto, int ownerId, LocalDateTime createdAt) {
        String sql = """
            INSERT INTO article (title, description, price, created_at, seller_id)
            VALUES (?, ?, ?, ?, ?)
            """;
        jdbcTemplate.update(sql, dto.title(), dto.description(), dto.price(), createdAt, ownerId);

        return jdbcTemplate.queryForObject("SELECT id FROM article WHERE title = ? AND seller_id = ?", Integer.class, dto.title(), ownerId);
    }
}
