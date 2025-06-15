package at.ac.tuwien.sepr.groupphase.backend.repository.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleCategory;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleStatus;
import at.ac.tuwien.sepr.groupphase.backend.entity.Article;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.repository.WishlistDao;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class WishlistJdbcDao implements WishlistDao {

    private final JdbcTemplate jdbcTemplate;

    public WishlistJdbcDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }


    @Override
    public void addArticleToWishlistOfUserById(int userId, int articleId) {
        String sql = """
        INSERT INTO wishlist_map (user_id, article_id)
        VALUES (?, ?)
            """;

        jdbcTemplate.update(sql, userId, articleId);
    }

    @Override
    public void removeArticleFromWishlistOfUserById(int userId, int articleId) {
        String sql = "DELETE FROM wishlist_map WHERE user_id = ? AND article_id = ?";
        int affected = jdbcTemplate.update(sql, userId, articleId);

        if (affected < 1) {
            throw new NotFoundException("Failed to delete wishlist mapping form user (" + userId + ") to article (" + articleId + ")");
        }
    }

    @Override
    public List<Article> getWishlistByUserId(int userId) {
        String sql = """
        SELECT a.*
        FROM article a
        JOIN wishlist_map w ON a.id = w.article_id
        JOIN app_user u ON a.seller_id = u.id
        WHERE w.user_id = ?
        AND u.status = 'ACTIVE'
            """;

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
            ArticleCategory.valueOf(rs.getString("category")),
            rs.getInt("seller_id")
        );
    }
}
