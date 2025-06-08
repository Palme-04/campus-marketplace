package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.WishlistEndpoint;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleCategory;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleStatus;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.Article;
import at.ac.tuwien.sepr.groupphase.backend.service.WishlistService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class WishlistEndpointTest {

    @Mock
    private WishlistService wishlistService;

    @InjectMocks
    private WishlistEndpoint wishlistEndpoint;

    private AutoCloseable closeable;

    @BeforeEach
    void setUp() {
        closeable = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void tearDown() throws Exception {
        closeable.close();
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }


    private void mockAuthenticatedUser(int id, String email) {
        ApplicationUser mockUser = new ApplicationUser();
        mockUser.setId(id);
        mockUser.setEmail(email);

        Authentication authentication = mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn(mockUser);

        SecurityContext context = mock(SecurityContext.class);
        when(context.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(context);
    }

    @Test
    void addArticleToWishlist_authenticatedUser_shouldReturnCreated() {
        // Arrange
        int userId = 1;
        int articleId = 100;
        mockAuthenticatedUser(userId, "user1@example.com");

        // Act
        ResponseEntity<?> response = wishlistEndpoint.addArticleToWishlist(articleId);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        verify(wishlistService).addArticleToWishlistOfUser(userId, articleId);
    }

    @Test
    void deleteArticleFromWishlist_authenticatedUser_shouldReturnNoContent() {
        // Arrange
        int userId = 2;
        int articleId = 200;
        mockAuthenticatedUser(userId, "user2@example.com");

        // Act
        ResponseEntity<?> response = wishlistEndpoint.deleteArticleFromWishlist(articleId);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        verify(wishlistService).removeArticleFromWishlistOfUser(userId, articleId);
    }

    @Test
    void getWishlist_authenticatedUser_shouldReturnArticleList() {
        // Arrange
        int userId = 3;
        mockAuthenticatedUser(userId, "user3@example.com");

        Article article1 = new Article(
            1,
            "Test Article 1",
            "Description 1",
            19.99,
            LocalDateTime.now(),
            ArticleStatus.AVAILABLE,
            ArticleCategory.AlgebraBooks,
            10
        );

        Article article2 = new Article(
            2,
            "Test Article 2",
            "Description 2",
            29.99,
            LocalDateTime.now(),
            ArticleStatus.SOLD,
            ArticleCategory.AlgebraBooks,
            11
        );

        List<Article> wishlist = List.of(article1, article2);

        when(wishlistService.getAllArticlesInWishlist(userId)).thenReturn(wishlist);

        // Act
        List<Article> result = wishlistEndpoint.getWishlist();

        // Assert
        assertThat(result).hasSize(2);
        assertThat(result).containsExactly(article1, article2);
    }
}
