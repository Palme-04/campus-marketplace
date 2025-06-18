package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleListDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleSearchDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleSearchResultListDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Article;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface ArticleService {

    int createArticle(ArticleCreateDto dto, int userId);

    List<Article> getAllArticles();

    int createArticleWithImages(ArticleCreateDto dto, int userId, List<MultipartFile> images) throws IOException;

    List<ArticleListDto> getAllArticlesWithImages(boolean includeInactiveUsers);

    List<ArticleListDto> getAllArticlesWithImages(int userId);

    List<ArticleListDto> getAllPurchasedArticlesWithImages(int userId);

    ArticleDetailDto getArticleById(int id);

    ArticleSearchResultListDto searchArticles(ArticleSearchDto searchParams, boolean includeInactiveUsers);

    void updateArticleWithImages(ArticleUpdateDto dto, int userId, List<MultipartFile> images, List<String> deleteImages) throws IOException;

    void deleteArticleById(int articleId, int userId) throws IOException;

    void adminDeleteArticlebyId(int id) throws IOException;
}
