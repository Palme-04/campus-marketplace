package at.ac.tuwien.sepr.groupphase.backend.repository.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleStatus;
import at.ac.tuwien.sepr.groupphase.backend.entity.Article;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArticleDao;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Repository
public class ArticleJdbcDao implements ArticleDao {

    private final JdbcTemplate jdbcTemplate;

    public ArticleJdbcDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Article getById(int id) {
        String sql = "SELECT * FROM article WHERE id = ?";
        List<Article> results = jdbcTemplate.query(sql, this::mapRow, id);

        if (results.isEmpty()) {
            throw new NotFoundException("No article found with id: " + id);
        }

        return results.get(0);
    }

    @Override
    public Article deleteById(int id) {
        Article toDelete = getById(id);

        String sql = "DELETE FROM article WHERE id = ?";
        int affected = jdbcTemplate.update(sql, id);

        if (affected < 1) {
            throw new NotFoundException("Failed to delete article with id: " + id);
        }

        return toDelete;
    }

    @Override
    public List<Article> getAllBySellerId(int sellerId) {
        String sql = "SELECT * FROM article WHERE seller_id = ?";
        return jdbcTemplate.query(sql, this::mapRow, sellerId);
    }

    @Override
    public List<Article> search(ArticleDetailDto searchParams) {
        // Placeholder: empty implementation
        return List.of();
    }

    @Override
    public int create(String title, String description, Double price, LocalDateTime createdAt, ArticleStatus status, int sellerId) {
        String sql = """
        INSERT INTO article (title, description, price, created_at, status, seller_id)
        VALUES (?, ?, ?, ?, ?, ?)
            """;

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, title);
            ps.setString(2, description);
            ps.setDouble(3, price);
            ps.setObject(4, createdAt);
            ps.setString(5, status.name());
            ps.setInt(6, sellerId);
            return ps;
        }, keyHolder);

        return Objects.requireNonNull(keyHolder.getKey()).intValue();
    }


    @Override
    public Article update(ArticleDetailDto dto) {
        String sql = """
            UPDATE article
            SET title = ?, description = ?, price = ?, created_at = ?, status = ?, seller_id = ?
            WHERE id = ?
            """;

        int affected = jdbcTemplate.update(sql,
            dto.title(),
            dto.description(),
            dto.price(),
            dto.createdAt(),
            dto.status().name(),
            dto.seller().id(),
            dto.id()
        );

        if (affected < 1) {
            throw new NotFoundException("Failed to update article with id: " + dto.id());
        }

        return getById(dto.id());
    }

    @Override
    public List<Article> getAll() {
        String sql = "SELECT * FROM article";
        return jdbcTemplate.query(sql, this::mapRow);
    }

    public List<Article> getAllFromUser(int userId) {

        String sql = "SELECT * FROM article WHERE seller_id = ?";

        return jdbcTemplate.query(sql, this::mapRow, userId);
    }

    private Article mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new Article(
            rs.getInt("id"),
            rs.getString("title"),
            rs.getString("description"),
            rs.getDouble("price"),
            rs.getTimestamp("created_at").toLocalDateTime(),
            ArticleStatus.valueOf(rs.getString("status")),
            rs.getInt("seller_id")
        );
    }
}
