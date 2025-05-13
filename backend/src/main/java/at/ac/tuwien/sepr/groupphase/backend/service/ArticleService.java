package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Article;

import java.util.List;

public interface ArticleService {

    int createArticle(ArticleCreateDto dto, int userId);

    List<Article> getAllArticles();

    ArticleDetailDto getArticleById(int id);
}
