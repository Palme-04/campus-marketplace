package at.ac.tuwien.sepr.groupphase.backend.integrationtest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;

import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;



@ActiveProfiles({"test", "datagen"})
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Sql(scripts = "/sql/insertData.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
public class ArticleEndpointTest {
    @Autowired
    private MockMvc mockMvc;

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

}