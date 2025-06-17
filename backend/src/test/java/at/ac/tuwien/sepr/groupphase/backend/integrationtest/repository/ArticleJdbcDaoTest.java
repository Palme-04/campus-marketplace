package at.ac.tuwien.sepr.groupphase.backend.integrationtest.repository;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleCategory;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleSearchDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleStatus;
import at.ac.tuwien.sepr.groupphase.backend.entity.Article;
import at.ac.tuwien.sepr.groupphase.backend.repository.impl.ArticleJdbcDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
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
        ArticleCategory[] categories = new ArticleCategory[]{ArticleCategory.LectureScriptCopies};
        ArticleSearchDto searchDto = new ArticleSearchDto("Mitschrift", categories, -1, -1, 0, 0, "created_at", "desc", false, 213, false);
        List<Article> foundArticles = articleJdbcDao.search(searchDto).getArticles();
        assertThat(foundArticles.size()).isEqualTo(2);

        Article expected1 = new Article(-1,
            "Analysis 1 Mitschrift",
            "Enthält alle Vorlesungsinhalte und Übungen.",
            9.99,
            LocalDateTime.of(2025, 5, 10, 12, 0, 0),
            ArticleStatus.AVAILABLE,
            ArticleCategory.LectureScriptCopies,
            -4
        );
        assertThat(foundArticles).contains(expected1);


        // change searchTerm
        searchDto = new ArticleSearchDto("Zusammenfassung", categories, -1, -1, 0, 0, "created_at", "desc", false, 213, false);
        foundArticles = articleJdbcDao.search(searchDto).getArticles();
        assertThat(foundArticles.size()).isEqualTo(2);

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

        Article expected2 = new Article(-2,
            "Technische Informatik Zusammenfassung",
            "Zusammenfassungen und Mindmaps zum gesamten Stoff.",
            14.50,
            LocalDateTime.of(2025, 5, 11, 12, 0, 0),
            ArticleStatus.AVAILABLE,
            ArticleCategory.LectureScriptCopies,
            -4
        );
        assertThat(foundArticles).contains(expected2);

        searchDto = new ArticleSearchDto(" ", categories, -1, -1, 0, 0, "created_at", "desc", false, 213, false);
        foundArticles = articleJdbcDao.search(searchDto).getArticles();

        assertThat(foundArticles.size()).isEqualTo(10);
    }
}