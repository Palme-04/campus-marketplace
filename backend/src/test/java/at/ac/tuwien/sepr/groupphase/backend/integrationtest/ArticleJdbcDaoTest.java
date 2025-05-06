package at.ac.tuwien.sepr.groupphase.backend.integrationtest;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.repository.impl.ArticleJdbcDao;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@TestPropertySource("classpath:application-test.yml")
public class ArticleJdbcDaoTest {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ArticleJdbcDao articleJdbcDao;

    private ArticleCreateDto sampleArticle;

    @BeforeEach
    void setUp() {
        jdbcTemplate.update("""
        INSERT INTO app_user (username, email, password, role, status)
        VALUES (?, ?, ?, ?, ?)
        """, "testuser", "user@example.com", "secret", "USER", "ACTIVE");

        sampleArticle = new ArticleCreateDto(
          "Test Article",
          "This is a test description",
          29.99,
          null
        );
    }

    @Test
    void createArticle_shouldReturnGeneratedId() {
        int userId = 1;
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

