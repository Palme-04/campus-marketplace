package at.ac.tuwien.sepr.groupphase.backend.repository.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleCategory;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleSearchDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleStatus;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleUpdateDto;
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
import java.util.ArrayList;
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
    public List<Article> search(ArticleSearchDto searchParams) {
        StringBuilder sql = new StringBuilder("SELECT * FROM article WHERE 1=1");

        // tokenize searchTerm (nach Leerzeichen)
        List<Object> args = new ArrayList<>();
        if (searchParams.searchTerm() != null && !searchParams.searchTerm().isBlank()) {
            String[] tokens = searchParams.searchTerm().trim().split("\\s+");
            for (String token : tokens) {
                sql.append(" AND (LOWER(title) LIKE ? OR LOWER(description) LIKE ?)");
                String likePattern = "%" + token.toLowerCase() + "%";
                args.add(likePattern);
                args.add(likePattern);
            }
        }

        // price
        if (searchParams.minPrice() >= 0) {
            sql.append(" AND price >= ?");
            args.add(searchParams.minPrice());
        }
        if (searchParams.maxPrice() >= 0) {
            sql.append(" AND price <= ?");
            args.add(searchParams.maxPrice());
        }

        // categories
        if (searchParams.categories() != null && searchParams.categories().length > 0) {
            sql.append(" AND (");
            for (int i = 0; i < searchParams.categories().length; i++) {
                if (i > 0) {
                    sql.append(" OR ");
                }
                sql.append("category = ?");
                args.add(searchParams.categories()[i].name());
            }
            sql.append(")");
        }
        return jdbcTemplate.query(sql.toString(), this::mapRow, args.toArray());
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
    public Article update(ArticleUpdateDto dto) {
        String sql = """
            UPDATE article
            SET title = ?, description = ?, price = ?, status = ?
            WHERE id = ?
            """;

        int affected = jdbcTemplate.update(sql,
            dto.title(),
            dto.description(),
            dto.price(),
            dto.status().name(),
            dto.id()
        );

        if (affected < 1) {
            throw new NotFoundException("Failed to update article with id: " + dto.id());
        }

        return getById(dto.id());
    }

    @Override
    public Article update(ArticleDetailDto dto) {
        return null;
    }

    @Override
    public List<Article> getAll() {
        String sql = "SELECT a.* FROM article a JOIN app_user u ON a.seller_id = u.id WHERE u.status = 'ACTIVE'";
        return jdbcTemplate.query(sql, this::mapRow);
    }

    @Override
    public List<Article> getAllold() {
        String sql = "SELECT * FROM article";
        return jdbcTemplate.query(sql, this::mapRow);
    }

    public List<Article> getAllFromUser(int userId) {

        String sql = "SELECT * FROM article WHERE seller_id = ?";

        return jdbcTemplate.query(sql, this::mapRow, userId);
    }

    @Override
    public void updateStatusById(int id, ArticleStatus status) {
        String sql = """
            UPDATE article
            SET status = ?
            WHERE id = ?
            """;

        int affected = jdbcTemplate.update(sql,
            status.name(),
            id
        );

        if (affected < 1) {
            throw new NotFoundException("Failed to update article with id: " + id);
        }
    }

    private Article mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new Article(
            rs.getInt("id"),
            rs.getString("title"),
            rs.getString("description"),
            rs.getDouble("price"),
            rs.getTimestamp("created_at").toLocalDateTime(),
            ArticleStatus.valueOf(rs.getString("status")),
            ArticleCategory.valueOf(rs.getString("category")),
            rs.getInt("seller_id")
        );
    }

    @Override
    public List<Article> getAllPurchasedByUser(int buyerId) {
        String sql = """
            SELECT a.id, a.title, a.description, p.amount AS price, p.paid_at as created_at, a.status, a.category, a.seller_id
            FROM article a
            JOIN payment p ON a.id = p.article_id
            WHERE p.buyer_id = ?
            """;
        return jdbcTemplate.query(sql, this::mapRow, buyerId);
    }
}
