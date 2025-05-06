package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.service.ArticleService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.file.attribute.UserPrincipal;
import java.util.Map;

@RestController
@RequestMapping("/api/articles")
public class ArticleEndpoint {

    private final ArticleService service;

    public ArticleEndpoint(ArticleService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<?> createArticle(@RequestBody ArticleCreateDto dto,
                                           @AuthenticationPrincipal UserPrincipal user) {
        int userId = 1; // TODO: extract from user
        int id = service.createArticle(dto, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", id));
    }

}
