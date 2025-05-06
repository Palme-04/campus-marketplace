package at.ac.tuwien.sepr.groupphase.backend.repository.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArticleJdbcDao;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.Objects;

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

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, dto.title());
            ps.setString(2, dto.description());
            ps.setBigDecimal(3, dto.price());
            ps.setObject(4, createdAt);
            ps.setInt(5, ownerId);
            return ps;
        }, keyHolder);

        return Objects.requireNonNull(keyHolder.getKey()).intValue();
    }

}
