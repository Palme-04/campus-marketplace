package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserStatus;
import at.ac.tuwien.sepr.groupphase.backend.entity.Article;
import at.ac.tuwien.sepr.groupphase.backend.repository.WishlistDao;
import at.ac.tuwien.sepr.groupphase.backend.service.ArticleService;
import at.ac.tuwien.sepr.groupphase.backend.service.WishlistService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WishlistServiceImpl implements WishlistService {

    private final WishlistDao wishlistDao;
    private final ArticleService articleService;

    public WishlistServiceImpl(WishlistDao wishlistDao,  ArticleService articleService) {
        this.wishlistDao = wishlistDao;
        this.articleService = articleService;
    }

    @Override
    public void addArticleToWishlistOfUser(int userId, int articleId) {
        ArticleDetailDto article = articleService.getArticleById(articleId);
        ApplicationUserDetailDto seller = article.seller();
        if (seller.status() != UserStatus.ACTIVE) {
            throw new IllegalStateException("Cannot add article from deactivated user to wishlist");
        }
        wishlistDao.addArticleToWishlistOfUserById(userId, articleId);
    }

    @Override
    public void removeArticleFromWishlistOfUser(int userId, int articleId) {
        wishlistDao.removeArticleFromWishlistOfUserById(userId, articleId);
    }

    @Override
    public List<Article> getAllArticlesInWishlist(int userId) {
        return wishlistDao.getWishlistByUserId(userId);
    }
}
