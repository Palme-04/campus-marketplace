package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleCategory;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleListDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleSearchDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleSearchResultListDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleUpdateRestDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserStatus;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.Article;
import at.ac.tuwien.sepr.groupphase.backend.exception.ArticleUnavailibleException;
import at.ac.tuwien.sepr.groupphase.backend.service.ArticleService;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/articles")
public class ArticleEndpoint {

    private final ArticleService service;
    private final UserService userService;

    private static final Logger LOGGER = LoggerFactory.getLogger(ArticleEndpoint.class);

    public ArticleEndpoint(ArticleService service, UserService userService) {
        this.service = service;
        this.userService = userService;
    }

    /*@PostMapping
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<?> createArticle(@RequestBody ArticleCreateDto dto) {
        ApplicationUser user = (ApplicationUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        LOGGER.info("Authenticated user '{}' (ID: {}) is creating an article", user.getEmail(), user.getId());

        int userId = user.getId();
        int id = service.createArticle(dto, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", id));
    }
*/

    @GetMapping
    public List<ArticleListDto> getAllArticles() {
        return service.getAllArticlesWithImages(false);
    }



    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<?> createArticle(
        @RequestPart("article") ArticleCreateDto dto,
        @RequestPart(value = "images", required = false) List<MultipartFile> images) throws IOException {

        ApplicationUser user = (ApplicationUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        int id = service.createArticleWithImages(dto, user.getId(), images);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", id));
    }


    @GetMapping("/{id}")
    public ResponseEntity<ArticleDetailDto> getArticleById(@PathVariable("id") int id) {
        LOGGER.warn(isAdmin() ? "User is an admin" : "User is not an admin");
        ArticleDetailDto dto = service.getArticleById(id);
        if (dto.seller().status() != UserStatus.ACTIVE && !isAdmin()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not allowed to perform this action.");
        }
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/search")
    public ArticleSearchResultListDto searchArticles(
        @RequestParam(name = "searchTerm", required = false) String searchTerm,
        @RequestParam(name = "minPrice", required = false) Double minPrice,
        @RequestParam(name = "maxPrice", required = false) Double maxPrice,
        @RequestParam(name = "categories", required = false) List<ArticleCategory> categories,
        @RequestParam(name = "page", required = false) Integer page,
        @RequestParam(name = "pageSize", required = false) Integer pageSize,
        @RequestParam(name = "sortBy", required = false) String sortBy,
        @RequestParam(name = "sortOrder", required = false) String sortOrder,
        @RequestParam(name = "doNotShowSold", required = true) boolean doNotShowSold,
        @RequestParam(name = "filterBySeller", required = true) boolean filterBySeller,
        @RequestParam(name = "sellerId", required = false) Integer sellerId
    ) {
        ArticleSearchDto searchDto = new ArticleSearchDto(
            searchTerm,
            categories != null ? categories.toArray(new ArticleCategory[0]) : new ArticleCategory[0],
            minPrice != null ? minPrice : -1,
            maxPrice != null ? maxPrice : -1,
            page != null ? page : -1,
            pageSize != null ? pageSize : -1,
            sortBy != null ? sortBy : "created_at",
            sortOrder != null ? sortOrder : "desc",
            doNotShowSold,
            sellerId != null ? sellerId : -1,
            filterBySeller
        );

        return service.searchArticles(searchDto, false);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<?> updateArticle(
        @PathVariable("id") int id,
        @RequestPart("article") ArticleUpdateRestDto dto,
        @RequestPart(value = "images", required = false) List<MultipartFile> images,
        @RequestPart(value = "deleteImages", required = false) List<String> deleteImages) throws IOException {
        ApplicationUser user = (ApplicationUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        service.updateArticleWithImages(dto.toUpdateDtoWithId(id), user.getId(), images, deleteImages);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<?> deleteArticle(@PathVariable("id") int id) throws IOException {
        ApplicationUser user = (ApplicationUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        service.deleteArticleById(id, user.getId());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/user/{id}")
    public List<ArticleListDto> getAllArticlesOfUser(@PathVariable("id") int userId) {
        LOGGER.warn(isAdmin() ? "User is an admin" : "User is not an admin");
        if (userService.findApplicationUserById(userId).status() != UserStatus.ACTIVE && !isAdmin()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not allowed to perform this action.");
        }
        return service.getAllArticlesWithImages(userId);
    }

    @GetMapping("/user/me/purchases")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public List<ArticleListDto> getPurchasedArticlesOfUser() {
        ApplicationUser user = (ApplicationUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return service.getAllPurchasedArticlesWithImages(user.getId());
    }

    private boolean isAdmin() {
        LOGGER.warn("Method isAdmin() called. Checking authorities...");

        SecurityContextHolder.getContext().getAuthentication().getAuthorities().forEach(a ->
            LOGGER.warn("Found authority: {}", a.getAuthority())
        );

        boolean isAdmin = SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        LOGGER.warn("isAdmin result: {}", isAdmin);
        return isAdmin;
    }


}

