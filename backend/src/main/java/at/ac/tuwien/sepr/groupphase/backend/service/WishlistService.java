package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.entity.Article;

import java.util.List;

public interface WishlistService {

    void addArticleToWishlistOfUser(int userId, int articleId);

    void removeArticleFromWishlistOfUser(int userId, int articleId);

    List<Article> getAllArticlesInWishlist(int userId);
}
