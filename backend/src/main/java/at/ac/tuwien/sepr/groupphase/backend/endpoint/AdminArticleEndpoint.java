package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleCategory;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleListDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleSearchDto;
import at.ac.tuwien.sepr.groupphase.backend.service.ArticleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/admin/articles")
@PreAuthorize("hasRole('ADMIN')")
public class AdminArticleEndpoint {
    private static final Logger LOGGER = LoggerFactory.getLogger(AdminArticleEndpoint.class);
    private final ArticleService articleService;

    public AdminArticleEndpoint(ArticleService articleService) {
        this.articleService = articleService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<ArticleListDto> getAllArticlesForAdmin() {
        return articleService.getAllArticlesWithImages(true);
    }

    @GetMapping("/search")
    @PreAuthorize("hasRole('ADMIN')")
    public List<ArticleListDto> searchArticles(
        @RequestParam(name = "searchTerm", required = false) String searchTerm,
        @RequestParam(name = "minPrice", required = false) Double minPrice,
        @RequestParam(name = "maxPrice", required = false) Double maxPrice,
        @RequestParam(name = "categories", required = false) List<ArticleCategory> categories
    ) {
        ArticleSearchDto searchDto = new ArticleSearchDto(
            searchTerm,
            categories != null ? categories.toArray(new ArticleCategory[0]) : new ArticleCategory[0],
            minPrice != null ? minPrice : -1,
            maxPrice != null ? maxPrice : -1
        );

        return articleService.searchArticles(searchDto, true);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteArticle(@PathVariable("id") int id) throws IOException {
        LOGGER.info("Admin deletes article with ID {}", id);
        articleService.adminDeleteArticlebyId(id);
        return ResponseEntity.noContent().build();
    }
}
