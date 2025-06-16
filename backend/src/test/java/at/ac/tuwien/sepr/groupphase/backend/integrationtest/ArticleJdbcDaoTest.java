package at.ac.tuwien.sepr.groupphase.backend.integrationtest;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleCategory;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleListDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleSearchDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleSearchResultDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Article;
import at.ac.tuwien.sepr.groupphase.backend.repository.impl.ArticleJdbcDao;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles({"test", "datagen"})
@SpringBootTest
@Transactional
@Sql(scripts = "/sql/insertData.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
public class ArticleJdbcDaoTest {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ArticleJdbcDao articleJdbcDao;

    private ArticleCreateDto sampleArticle;

    private static final Logger log = LoggerFactory.getLogger(ArticleJdbcDaoTest.class);

    @BeforeEach
    void setUp() {
        sampleArticle = new ArticleCreateDto(
          "Test Article",
          "This is a test description",
          29.99,
          ArticleCategory.LectureScriptCopies,
          null
        );
    }

    @Test
    void createArticle_shouldReturnGeneratedId() {
        int userId = -8;  // Benutzer-ID ist jetzt sicher vorhanden
        int generatedId = articleJdbcDao.create(
          sampleArticle.title(),
          sampleArticle.description(),
          sampleArticle.price(),
          LocalDateTime.now(),
          ArticleStatus.AVAILABLE,
          userId
        );

        assertThat(generatedId).isGreaterThan(0);
    }

    @Test
    void search_shouldReturnCorrectListOfArticles () {
        ArticleCategory[] categories = new ArticleCategory[]{ArticleCategory.AlgebraBooks, ArticleCategory.LectureScriptCopies};
        ArticleSearchDto searchDto = new ArticleSearchDto("new", categories, -1, -1, 0, 0, "created_at", "desc", false, 213, false);
        List<Article> foundArticles = articleJdbcDao.search(searchDto).getArticles();
        assertThat(foundArticles.size()).isEqualTo(2);
        Article shouldContain = new Article(-5,
            "Smartphone", "Almost new Pixel 7, no scratches",
            499.50,
            LocalDateTime.of(2025, 5, 9, 11, 15, 0),
            ArticleStatus.AVAILABLE,
            ArticleCategory.LectureScriptCopies,
            -8
        );
        assertThat(foundArticles).contains(shouldContain);


        // change searchTerm
        categories = new ArticleCategory[]{ArticleCategory.AlgebraBooks, ArticleCategory.LectureScriptCopies};
        searchDto = new ArticleSearchDto("new LED", categories, -1, -1, 0, 0, "created_at", "desc", false, 213, false);
        foundArticles = articleJdbcDao.search(searchDto).getArticles();
        assertThat(foundArticles.size()).isEqualTo(1);

        // change categories
        categories = new ArticleCategory[]{ArticleCategory.AlgebraBooks};
        searchDto = new ArticleSearchDto("new", categories, -1, -1, 0, 0, "created_at", "desc", false, 213, false);
        foundArticles = articleJdbcDao.search(searchDto).getArticles();
        assertThat(foundArticles.size()).isEqualTo(0);

        // change minPrice
        categories = new ArticleCategory[]{ArticleCategory.AlgebraBooks, ArticleCategory.LectureScriptCopies};
        searchDto = new ArticleSearchDto("new", categories, 40.00, -1, 0, 0, "created_at", "desc", false, 213, false);
        foundArticles = articleJdbcDao.search(searchDto).getArticles();
        assertThat(foundArticles.size()).isEqualTo(1);

        // change maxPrice
        categories = new ArticleCategory[]{ArticleCategory.AlgebraBooks, ArticleCategory.LectureScriptCopies};
        searchDto = new ArticleSearchDto("new", categories, -1, 40.00, 0, 0, "created_at", "desc", false, 213, false);
        foundArticles = articleJdbcDao.search(searchDto).getArticles();
        assertThat(foundArticles.size()).isEqualTo(1);

        // no restrictions
        categories = new ArticleCategory[]{ArticleCategory.AlgebraBooks, ArticleCategory.LectureScriptCopies};
        searchDto = new ArticleSearchDto(" ", categories, -1, -1, 0, 0, "created_at", "desc", false, 213, false);
        foundArticles = articleJdbcDao.search(searchDto).getArticles();
        log.warn("########################");
        for (Article foundArticle:foundArticles) {
            System.out.println(foundArticle.id());
        }
        assertThat(foundArticles.size()).isEqualTo(10);
    }
}