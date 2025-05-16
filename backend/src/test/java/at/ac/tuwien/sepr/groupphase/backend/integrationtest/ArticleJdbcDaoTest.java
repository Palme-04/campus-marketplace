package at.ac.tuwien.sepr.groupphase.backend.integrationtest;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleCategory;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.repository.impl.ArticleJdbcDao;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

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

    @BeforeEach
    void setUp() {
        sampleArticle = new ArticleCreateDto(
          "Test Article",
          "This is a test description",
          29.99,
          null
        );
    }

    @Test
    void createArticle_shouldReturnGeneratedId() {
        int userId = 1;  // Benutzer-ID ist jetzt sicher vorhanden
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
}


