package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.entity.Article;
import at.ac.tuwien.sepr.groupphase.backend.repository.WishlistDao;
import at.ac.tuwien.sepr.groupphase.backend.service.WishlistService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WishlistServiceImpl implements WishlistService {

    private final WishlistDao wishlistDao;

    public WishlistServiceImpl(WishlistDao wishlistDao) {
        this.wishlistDao = wishlistDao;
    }

    @Override
    public void addArticleToWishlistOfUser(int userId, int articleId) {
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
