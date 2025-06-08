package at.ac.tuwien.sepr.groupphase.backend.integrationtest.repository;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleCategory;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleStatus;
import at.ac.tuwien.sepr.groupphase.backend.entity.Article;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.repository.impl.WishlistJdbcDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ActiveProfiles({"test", "datagen"})
@SpringBootTest
@Import(WishlistJdbcDao.class)
@Transactional
public class WishlistJdbcDaoTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private WishlistJdbcDao dao;

    private int userId = 1;
    private int articleId = 100;

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("""
            INSERT INTO app_user (id, username, email, password, role, status)
            VALUES (1, 'wishlistuser', 'w@test.com', 'pw', 'USER', 'ACTIVE')
        """);

        jdbcTemplate.update("""
            INSERT INTO article (id, title, description, price, created_at, status, category, seller_id)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
        """, articleId, "Wunschbuch", "Sehr gutes Buch", 12.99,
            LocalDateTime.now(), "AVAILABLE", "AlgebraBooks", userId);
    }

    @Test
    void addArticleToWishlistOfUserById_shouldInsertMapping() {
        dao.addArticleToWishlistOfUserById(userId, articleId);

        Integer count = jdbcTemplate.queryForObject("""
            SELECT COUNT(*) FROM wishlist_map WHERE user_id = ? AND article_id = ?
        """, Integer.class, userId, articleId);

        assertThat(count).isEqualTo(1);
    }

    @Test
    void removeArticleFromWishlistOfUserById_shouldDeleteMapping() {
        jdbcTemplate.update("INSERT INTO wishlist_map (user_id, article_id) VALUES (?, ?)", userId, articleId);

        dao.removeArticleFromWishlistOfUserById(userId, articleId);

        Integer count = jdbcTemplate.queryForObject("""
            SELECT COUNT(*) FROM wishlist_map WHERE user_id = ? AND article_id = ?
        """, Integer.class, userId, articleId);

        assertThat(count).isEqualTo(0);
    }

    @Test
    void removeArticleFromWishlistOfUserById_shouldThrow_ifNoMappingExists() {
        assertThatThrownBy(() ->
            dao.removeArticleFromWishlistOfUserById(userId, articleId)
        ).isInstanceOf(NotFoundException.class)
            .hasMessageContaining("Failed to delete wishlist mapping");
    }

    @Test
    void getWishlistByUserId_shouldReturnArticles() {
        jdbcTemplate.update("INSERT INTO wishlist_map (user_id, article_id) VALUES (?, ?)", userId, articleId);

        List<Article> wishlist = dao.getWishlistByUserId(userId);

        assertThat(wishlist).hasSize(1);
        Article article = wishlist.getFirst();
        assertThat(article.id()).isEqualTo(articleId);
        assertThat(article.title()).isEqualTo("Wunschbuch");
        assertThat(article.category()).isEqualTo(ArticleCategory.AlgebraBooks);
        assertThat(article.status()).isEqualTo(ArticleStatus.AVAILABLE);
    }


    @Test
    void getWishlistByUserId_shouldReturnEmptyList_ifNoEntries() {
        List<Article> wishlist = dao.getWishlistByUserId(userId);
        assertThat(wishlist).isEmpty();
    }
}
