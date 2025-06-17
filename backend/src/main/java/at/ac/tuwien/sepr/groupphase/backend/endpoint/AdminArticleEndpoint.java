package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.service.ArticleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@RequestMapping("/api/admin/articles")
@PreAuthorize("hasRole('ADMIN')")
public class AdminArticleEndpoint {
    private static final Logger LOGGER = LoggerFactory.getLogger(AdminArticleEndpoint.class);
    private final ArticleService articleService;

    public AdminArticleEndpoint(ArticleService articleService) {
        this.articleService = articleService;
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteArticle(@PathVariable("id") int id) throws IOException {
        LOGGER.info("Admin deletes article with ID {}", id);
        articleService.adminDeleteArticlebyId(id);
        return ResponseEntity.noContent().build();
    }
}
