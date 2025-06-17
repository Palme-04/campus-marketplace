package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestExecutionListeners;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Base64;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({"test", "datagen"})
@Transactional
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class ArticleEndpointTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();
        resetDatabase();
        insertTestUser();
        insertTestArticles();
        mockAuthenticatedUser();
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    private void resetDatabase() {
        jdbcTemplate.update("DELETE FROM wishlist_map");
        jdbcTemplate.update("DELETE FROM article_image");
        jdbcTemplate.update("DELETE FROM article");
        jdbcTemplate.update("DELETE FROM report");
        jdbcTemplate.update("DELETE FROM violations_map");
        jdbcTemplate.update("DELETE FROM blocklist_map");
        jdbcTemplate.update("DELETE FROM chat");
        jdbcTemplate.update("DELETE FROM message");
        jdbcTemplate.update("DELETE FROM payment");
        jdbcTemplate.update("DELETE FROM password_reset_token");
        jdbcTemplate.update("DELETE FROM app_user");
    }


    private void insertTestUser() {
        jdbcTemplate.update("""
            INSERT INTO app_user (id, username, email, password, role, status)
            VALUES (-8, 'testuser', 'user@example.com', 'pw', 'USER', 'ACTIVE')
        """);
    }

    private void insertTestArticles() {
        jdbcTemplate.update("""
            INSERT INTO article (id, title, description, price, created_at, status, category, seller_id)
            VALUES (-1, 'Old Article', 'Old', 20, CURRENT_TIMESTAMP, 'AVAILABLE', 'AlgebraBooks', -8)
        """);

        jdbcTemplate.update("""
            INSERT INTO article (id, title, description, price, created_at, status, category, seller_id)
            VALUES (-2, 'Desk Lamp', 'For studying', 60, CURRENT_TIMESTAMP, 'AVAILABLE', 'LectureScriptCopies', -8)
        """);
    }

    private void mockAuthenticatedUser() {
        ApplicationUser user = new ApplicationUser();
        user.setId(-8);
        user.setEmail("user@example.com");

        var authorities = List.of(new SimpleGrantedAuthority("ROLE_USER"));
        var auth = new UsernamePasswordAuthenticationToken(user, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    @Test
    @WithMockUser(roles = "USER")
    void search_shouldReturnExpectedResults() throws Exception {
        mockMvc.perform(get("/api/articles/search")
                .param("searchTerm", "lamp")
                .param("minPrice", "10")
                .param("maxPrice", "1000")
                .param("categories", "LectureScriptCopies")
                .param("categories", "AlgebraBooks")
                .param("page", "0")
                .param("pageSize", "1")
                .param("doNotShowSold", "false")
                .param("filterBySeller", "false")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.articles.length()").value(1))
            .andExpect(jsonPath("$.articles[0].title").value("Desk Lamp"))
            .andExpect(jsonPath("$.totalCount").value(1));

    }

    @Test
    void getAllArticles_shouldReturnOk() throws Exception {
        mockMvc.perform(get("/api/articles"))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    void getArticleById_shouldReturnOk() throws Exception {
        mockMvc.perform(get("/api/articles/-1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(-1));
    }

    @Test
    void getArticlesOfUser_shouldReturnList() throws Exception {
        mockMvc.perform(get("/api/articles/user/-8"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void createArticle_shouldReturnCreated() throws Exception {
        String json = """
            {
                "title": "Test Article",
                "description": "Created via test",
                "price": 50,
                "category": "AlgebraBooks",
                "status": "AVAILABLE"
            }
            """;

        MockMultipartFile articlePart = new MockMultipartFile(
            "article", "article.json", "application/json", json.getBytes()
        );

        mockMvc.perform(multipart("/api/articles")
                .file(articlePart))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").isNumber());
    }

    @Test
    void updateArticle_shouldReturnOk() throws Exception {
        String json = """
            {
                "title": "Updated Title",
                "description": "Updated",
                "price": 123,
                "category": "AlgebraBooks",
                "status": "AVAILABLE"
            }
            """;

        MockMultipartFile articlePart = new MockMultipartFile(
            "article", "update.json", "application/json", json.getBytes()
        );

        mockMvc.perform(multipart("/api/articles/-1")
                .file(articlePart)
                .with(req -> {
                    req.setMethod("PUT");
                    return req;
                }))
            .andExpect(status().isOk());
    }

    @Test
    void deleteArticle_shouldReturnNoContent() throws Exception {
        mockMvc.perform(delete("/api/articles/-1"))
            .andExpect(status().isNoContent());
    }
}
