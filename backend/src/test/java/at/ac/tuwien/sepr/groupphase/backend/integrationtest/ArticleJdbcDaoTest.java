package at.ac.tuwien.sepr.groupphase.backend.integrationtest;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleCategories;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleSearchDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleStatus;
import at.ac.tuwien.sepr.groupphase.backend.entity.Article;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.repository.impl.ArticleJdbcDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@JdbcTest
@Import(ArticleJdbcDao.class)
public class ArticleJdbcDaoTest {

    @Autowired
    private JdbcClient jdbcClient;

    @Autowired
    private ArticleJdbcDao articleJdbcDao;

    @BeforeEach
    void setUp(){
        jdbcClient.sql("""
            INSERT INTO app_user (id, username, email, password, role, status)
            VALUES ('1', 'testuser', 'test@email.com', 'hashedpw', 'USER', 'ACTIVE')
        """).update();
        jdbcClient.sql("""
            INSERT INTO article (title, description, price, created_at, status, category, seller_id)
            VALUES ('bicycle', 'old and rusty', '5.99', '2025-05-06T14:30:15', 'AVAILABLE', 'LectureScriptCopies', '1')
        """).update();
        jdbcClient.sql("""
            INSERT INTO article (title, description, price, created_at, status, category, seller_id)
            VALUES ('article2',   'description2',  '1.00', '2025-05-06T14:30:15', 'AVAILABLE', 'LectureScriptCopies', '1')
        """).update();

        jdbcClient.sql("""
            INSERT INTO article (title, description, price, created_at, status, category, seller_id)
            VALUES ('article3',   'description3',  '2.00', '2025-05-06T14:30:16', 'AVAILABLE', 'LectureScriptCopies', '1')
        """).update();

        jdbcClient.sql("""
            INSERT INTO article (title, description, price, created_at, status, category, seller_id)
            VALUES ('article4',   'description4',  '3.00', '2025-05-06T14:30:17', 'AVAILABLE', 'LectureScriptCopies', '1')
        """).update();

        jdbcClient.sql("""
            INSERT INTO article (title, description, price, created_at, status, category, seller_id)
            VALUES ('article5',   'description5',  '4.00', '2025-05-06T14:30:18', 'AVAILABLE', 'LectureScriptCopies', '1')
        """).update();

        jdbcClient.sql("""
            INSERT INTO article (title, description, price, created_at, status, category, seller_id)
            VALUES ('article6',   'description6',  '5.00', '2025-05-06T14:30:19', 'AVAILABLE', 'AlgebraBooks', '1')
        """).update();

        jdbcClient.sql("""
            INSERT INTO article (title, description, price, created_at, status, category, seller_id)
            VALUES ('article7',   'description7',  '6.00', '2025-05-06T14:30:20', 'AVAILABLE', 'LectureScriptCopies', '1')
        """).update();

        jdbcClient.sql("""
            INSERT INTO article (title, description, price, created_at, status, category, seller_id)
            VALUES ('article8',   'description8',  '7.00', '2025-05-06T14:30:21', 'AVAILABLE', 'LectureScriptCopies', '1')
        """).update();

        jdbcClient.sql("""
            INSERT INTO article (id, title, description, price, created_at, status, category, seller_id)
            VALUES ('199', 'toDelete',   'old and rusty',  '7.00', '2025-05-06T14:30:21', 'AVAILABLE', 'LectureScriptCopies', '1')
        """).update();
    }

    @Test
    void getById_shouldReturnArticle() {
        Article newArticle = articleJdbcDao.getById(199);

        assertThat(newArticle.id()).isEqualTo(199);
        assertThat(newArticle.title()).isEqualTo("toDelete");
        assertThat(newArticle.description()).isEqualTo("old and rusty");
        assertThat(newArticle.price()).isEqualTo(7.00);
        assertThat(newArticle.createdAt()).isEqualTo(LocalDateTime.of(2025, 5, 6, 14, 30, 21));
        assertThat(newArticle.status()).isEqualTo(ArticleStatus.AVAILABLE);
        assertThat(newArticle.category()).isEqualTo(ArticleCategories.LectureScriptCopies);
        assertThat(newArticle.sellerId()).isEqualTo(1);
    }

    @Test
    void deleteById_shouldDeleteArticle(){
        articleJdbcDao.deleteById(199);
        try {
            articleJdbcDao.getById(199);
        } catch (NotFoundException e) {
            assertThat(e.getMessage()).contains("No article with ID 199 found");
        }
    }

    @Test
    void getAllBySellerId_shouldReturnAllTheArticlesOfACertainSeller() {
        List<Article> articlesOfSeller1 = articleJdbcDao.getAllBySellerId(1);

        assertThat(articlesOfSeller1).hasSize(9);
        for (Article article : articlesOfSeller1) {
            assertThat(articlesOfSeller1).contains(articleJdbcDao.getById(article.id()));
        }
    }

    void search_returnsAllTheArticlesThatItShould() {
        ArticleSearchDto searchParamsNoLimit = new ArticleSearchDto(
            "article",
            3.00,
            6.00,
            ArticleCategories.LectureScriptCopies,
            null
        );

        ArticleSearchDto searchParamsLimit2 = new ArticleSearchDto(
            "description",
            3.00,
            6.00,
            ArticleCategories.LectureScriptCopies,
            2
        );

        List<Article> searchResultsNoLimit = articleJdbcDao.search(searchParamsNoLimit);
        List<Article> searchResultsLimit2 = articleJdbcDao.search(searchParamsLimit2);

        assertThat(searchResultsNoLimit).hasSize(3);
        assertThat(searchResultsLimit2).hasSize(2);

    }

    @Test
    void create_shouldCreateArticlesCorrectly() {
        LocalDateTime date = LocalDateTime.of(2025, 5, 6, 14, 30, 15);
        ArticleCreateDto newArticleToCreate = new ArticleCreateDto(
            "newArticle",
            "newArticleDesc",
            6.00,
            date,
            ArticleStatus.AVAILABLE,
            null,
            ArticleCategories.AlgebraBooks,
            1
        );
        Article createdArticle = articleJdbcDao.create(newArticleToCreate);

        assertThat(articleJdbcDao.getById(createdArticle.id())).isEqualTo(createdArticle);
    }

    @Test
    void create_shouldUpdateArticlesCorrectly() {
        LocalDateTime date = LocalDateTime.of(2025, 5, 6, 14, 30, 58);
        ArticleDetailDto articleUpdateValues = new ArticleDetailDto(
            199,
            "updatedArticle",
            "updatedArticleDesc",
            5.00,
            date,
            ArticleStatus.RESERVED,
            null,
            ArticleCategories.LectureScriptCopies,
            new ApplicationUserDetailDto(1, null, null, null ,null)
        );
        Article updatedArticle = articleJdbcDao.update(articleUpdateValues);

        assertThat(articleJdbcDao.getById(199)).isEqualTo(updatedArticle);
    }
}
