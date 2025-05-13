package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.Article;

import java.util.List;

public interface WishlistDao {
    void addArticleToWishlistOfUserById(int userId, int articleId);

    void removeArticleFromWishlistOfUserById(int userId, int articleId);

    List<Article> getWishlistByUserId(int userId);
}
