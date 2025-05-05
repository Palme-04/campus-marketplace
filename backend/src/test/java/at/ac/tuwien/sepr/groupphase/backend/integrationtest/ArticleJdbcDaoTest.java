package at.ac.tuwien.sepr.groupphase.backend.integrationtest;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.repository.impl.ArticleJdbcDaoImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@JdbcTest
@Import(ArticleJdbcDaoImpl.class)
public class ArticleJdbcDaoTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ArticleJdbcDaoImpl articleJdbcDao;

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
            new BigDecimal("29.99")
        );
    }

    @Test
    void createArticle_shouldReturnGeneratedId() {
        int userId = 1;
        int generatedId = articleJdbcDao.create(sampleArticle, userId, LocalDateTime.now());

        assertThat(generatedId).isGreaterThan(0);
    }
}
