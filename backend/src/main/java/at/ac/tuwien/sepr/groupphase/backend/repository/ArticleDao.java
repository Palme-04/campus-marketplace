package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleCategory;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleSearchDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleStatus;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleSearchResultDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Article;

import java.time.LocalDateTime;
import java.util.List;

public interface ArticleDao {
    Article getById(int id);

    Article deleteById(int id);

    List<Article> getAllBySellerId(int sellerId);

    ArticleSearchResultDto search(ArticleSearchDto searchParams, boolean includeInactiveUsers);

    int create(String title, String description, Double price, LocalDateTime createdAt, ArticleStatus status, ArticleCategory category, int sellerId);

    List<Article> getAll(boolean includeInactiveUsers);

    Article update(ArticleUpdateDto dto);

    Article update(ArticleDetailDto dto);

    List<Article> getAllFromUser(int userId);

    void updateStatusById(int id, ArticleStatus status);

    List<Article> getAllPurchasedByUser(int buyerId);
}
