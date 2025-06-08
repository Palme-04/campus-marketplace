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
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestExecutionListeners;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Base64;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@TestExecutionListeners(listeners = {
    org.springframework.test.context.support.DependencyInjectionTestExecutionListener.class,
    org.springframework.test.context.support.DirtiesContextTestExecutionListener.class,
    org.springframework.test.context.web.ServletTestExecutionListener.class
})
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ActiveProfiles({"test", "datagen"})
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Sql(scripts = "/sql/insertData.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
public class ArticleEndpointTest {

    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        // expliziter Reset vor jedem Test (nicht auf Context angewiesen)
        SecurityContextHolder.clearContext();
        mockAuthenticatedUser();
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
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
    void search_shouldReturnExpectedResults() throws Exception {
        mockMvc.perform(get("/api/articles/search")
                .param("searchTerm", "lamp")
                .param("minPrice", "10")
                .param("maxPrice", "1000")
                .param("categories", "LectureScriptCopies")
                .param("categories", "AlgebraBooks")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].title").value("Desk Lamp"));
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
            .andExpect(jsonPath("$.length()").isNumber());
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

    private MockMultipartFile createValidTestJpeg() {
        byte[] tinyJpeg = Base64.getDecoder().decode(
            "/9j/4AAQSkZJRgABAQEASABIAAD/2wBDAAICAgICAgMCAgIDAwMDBAYEBAQEBQYFBQUFBggGBgYGBwcICQsJCAgKCAgHDAwMDAwYFhYWFhYaGhoaGh/2wBDAQMDAwQDBAgEBAgYEBggGBggYGBggYGBggYGBggYGBggYGBggYGBggYGBggYGBggYGBggYGBggYGBggYGBj/wAARCAAQABADASIAAhEBAxEB/8QAFwABAQEBAAAAAAAAAAAAAAAAAAQFA//EABYQAQEBAAAAAAAAAAAAAAAAAAEAA//aAAwDAQACEAMQAAAB6y0h/8QAFhEBAQEAAAAAAAAAAAAAAAAAABEB/9oACAEBAAEFAk//xAAVEQEBAAAAAAAAAAAAAAAAAAAQEf/aAAgBAgEBPwGn/8QAFREBAQAAAAAAAAAAAAAAAAAAABH/2gAIAQMBAT8Bp//Z"
        );

        return new MockMultipartFile("images", "valid.jpg", "image/jpeg", tinyJpeg);
    }
}
