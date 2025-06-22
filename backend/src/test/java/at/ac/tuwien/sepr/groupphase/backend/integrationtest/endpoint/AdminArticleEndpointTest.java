package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.*;
import at.ac.tuwien.sepr.groupphase.backend.service.ArticleService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AdminArticleEndpointTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ArticleService articleService;

    @TestConfiguration
    static class MockConfig {
        @Bean
        @Primary
        public ArticleService articleService() {
            return Mockito.mock(ArticleService.class);
        }
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAllArticlesForAdmin_shouldReturnList() throws Exception {
        ArticleListDto article1 = new ArticleListDto(
            1,
            "Artikel Eins",
            "Beschreibung Eins",
            19.99,
            LocalDateTime.of(2024, 1, 1, 10, 0),
            ArticleStatus.AVAILABLE,
            ArticleCategory.AlgebraBooks,
            100,
            List.of("bild1.jpg")
        );

        ArticleListDto article2 = new ArticleListDto(
            2,
            "Artikel Zwei",
            "Beschreibung Zwei",
            29.99,
            LocalDateTime.of(2024, 2, 1, 11, 30),
            ArticleStatus.SOLD,
            ArticleCategory.AlgebraBooks,
            101,
            List.of("bild2.jpg", "bild3.jpg")
        );

        when(articleService.getAllArticlesWithImages(true)).thenReturn(List.of(article1, article2));

        mockMvc.perform(get("/api/admin/articles")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(2)))
            .andExpect(jsonPath("$[0].title").value("Artikel Eins"))
            .andExpect(jsonPath("$[0].status").value("AVAILABLE"))
            .andExpect(jsonPath("$[1].imageFilenames", hasSize(2)))
            .andExpect(jsonPath("$[1].price").value(29.99));
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void searchArticles_shouldReturnResult() throws Exception {
        ArticleSearchResultListDto resultList = new ArticleSearchResultListDto(List.of(), 0);
        when(articleService.searchArticles(any(ArticleSearchDto.class), eq(false))).thenReturn(resultList);

        mockMvc.perform(get("/api/admin/articles/search")
                .param("searchTerm", "Kunst")
                .param("minPrice", "10.0")
                .param("maxPrice", "100.0")
                .param("categories", "AlgebraBooks")
                .param("page", "1")
                .param("pageSize", "10")
                .param("sortBy", "price")
                .param("sortOrder", "asc")
                .param("doNotShowSold", "true")
                .param("filterBySeller", "true")
                .param("sellerId", "42")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.articles").isArray())
            .andExpect(jsonPath("$.totalCount").value(0));

        // Verify and inspect captured DTO
        ArgumentCaptor<ArticleSearchDto> captor = ArgumentCaptor.forClass(ArticleSearchDto.class);
        verify(articleService).searchArticles(captor.capture(), eq(false));
        ArticleSearchDto dto = captor.getValue();

        assert dto.searchTerm().equals("Kunst");
        assert dto.minPrice() == 10.0;
        assert dto.maxPrice() == 100.0;
        assert dto.page() == 1;
        assert dto.pageSize() == 10;
        assert dto.sortBy().equals("price");
        assert dto.sortOrder().equals("asc");
        assert dto.doNotShowSold();
        assert dto.filterBySeller();
        assert dto.sellerId() == 42;
        assert dto.categories().length == 1 && dto.categories()[0] == ArticleCategory.AlgebraBooks;
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteArticle_shouldReturnNoContent() throws Exception {
        doNothing().when(articleService).adminDeleteArticlebyId(42);

        mockMvc.perform(delete("/api/admin/articles/42"))
            .andExpect(status().isNoContent());

        verify(articleService).adminDeleteArticlebyId(42);
    }

    @Test
    @WithMockUser(roles = "USER") // Kein Admin
    void endpoints_shouldReturnForbiddenForNonAdmin() throws Exception {
        mockMvc.perform(get("/api/admin/articles"))
            .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/admin/articles/search")
                .param("doNotShowSold", "true")
                .param("filterBySeller", "false"))
            .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/admin/articles/1"))
            .andExpect(status().isForbidden());
    }
}
