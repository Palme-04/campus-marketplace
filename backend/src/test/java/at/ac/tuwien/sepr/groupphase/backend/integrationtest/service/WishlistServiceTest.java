package at.ac.tuwien.sepr.groupphase.backend.integrationtest.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleCategory;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleStatus;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserStatus;
import at.ac.tuwien.sepr.groupphase.backend.entity.Article;
import at.ac.tuwien.sepr.groupphase.backend.repository.WishlistDao;
import at.ac.tuwien.sepr.groupphase.backend.service.ArticleService;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.WishlistServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class WishlistServiceTest {

    @Mock
    private WishlistDao wishlistDao;

    @Mock
    private ArticleService articleService;

    @InjectMocks
    private WishlistServiceImpl wishlistService;

    private ApplicationUserDetailDto activeSeller;
    private ApplicationUserDetailDto deactivatedSeller;
    private ArticleDetailDto articleFromActiveSeller;
    private ArticleDetailDto articleFromDeactivatedSeller;

    @BeforeEach
    void setUp() {
        activeSeller = new ApplicationUserDetailDto(
            2, "seller_active", "seller@active.com", "USER",
            UserStatus.ACTIVE, null, "1010", "Vienna",
            "Seller", "Active", "An active seller."
        );

        deactivatedSeller = new ApplicationUserDetailDto(
            3, "seller_disabled", "seller@off.com", "USER",
            UserStatus.DISABLED, null, "8010", "Graz",
            "Seller", "Disabled", "A disabled seller."
        );

        articleFromActiveSeller = new ArticleDetailDto(101, "Functional Book", "A book that works", 19.99,
            LocalDateTime.now(), ArticleStatus.AVAILABLE, ArticleCategory.LectureScriptCopies, List.of(), activeSeller);

        articleFromDeactivatedSeller = new ArticleDetailDto(102, "Broken Book", "A book from a gone seller", 9.99,
            LocalDateTime.now(), ArticleStatus.AVAILABLE, ArticleCategory.LectureScriptCopies, List.of(), deactivatedSeller);
    }

    @Test
    void addArticleToWishlistOfUser_whenSellerIsActive_shouldCallDaoMethod() {
        int userId = 1;
        int articleId = 101;
        when(articleService.getArticleById(articleId)).thenReturn(articleFromActiveSeller);

        wishlistService.addArticleToWishlistOfUser(userId, articleId);

        verify(articleService).getArticleById(articleId);
        verify(wishlistDao).addArticleToWishlistOfUserById(userId, articleId);
    }

    @Test
    void addArticleToWishlistOfUser_whenSellerIsDeactivated_shouldThrowIllegalStateException() {
        int userId = 1;
        int articleId = 102;
        when(articleService.getArticleById(articleId)).thenReturn(articleFromDeactivatedSeller);

        assertThatThrownBy(() -> wishlistService.addArticleToWishlistOfUser(userId, articleId))
            .isInstanceOf(IllegalStateException.class)
            .hasMessage("Cannot add article from deactivated user to wishlist");
        verify(wishlistDao, never()).addArticleToWishlistOfUserById(anyInt(), anyInt());
    }

    @Test
    void removeArticleFromWishlistOfUser_shouldCallDaoMethod() {
        int userId = 1;
        int articleId = 101;
        doNothing().when(wishlistDao).removeArticleFromWishlistOfUserById(userId, articleId);

        wishlistService.removeArticleFromWishlistOfUser(userId, articleId);

        verify(wishlistDao, times(1)).removeArticleFromWishlistOfUserById(userId, articleId);
    }

    @Test
    void getAllArticlesInWishlist_whenUserHasItems_shouldReturnListOfArticles() {
        int userId = 1;
        List<Article> expectedArticles = List.of(
            new Article(101, "Book One", "Desc 1", 10.0, LocalDateTime.now(), ArticleStatus.AVAILABLE, ArticleCategory.AlgebraBooks, 2),
            new Article(103, "Book Two", "Desc 2", 20.0, LocalDateTime.now(), ArticleStatus.AVAILABLE, ArticleCategory.LectureScriptCopies, 3)
        );
        when(wishlistDao.getWishlistByUserId(userId)).thenReturn(expectedArticles);

        List<Article> actualArticles = wishlistService.getAllArticlesInWishlist(userId);

        assertThat(actualArticles)
            .isNotNull()
            .hasSize(2)
            .isEqualTo(expectedArticles);
    }

    @Test
    void getAllArticlesInWishlist_whenWishlistIsEmpty_shouldReturnEmptyList() {
        int userId = 5;
        when(wishlistDao.getWishlistByUserId(userId)).thenReturn(Collections.emptyList());

        List<Article> actualArticles = wishlistService.getAllArticlesInWishlist(userId);

        assertThat(actualArticles)
            .isNotNull()
            .isEmpty();
    }
}