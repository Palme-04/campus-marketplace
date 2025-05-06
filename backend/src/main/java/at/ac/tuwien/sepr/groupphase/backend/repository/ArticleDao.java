package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleSearchDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Article;

import java.util.List;

public interface ArticleDao {
    Article getById(int id);

    Article deleteById(int id);

    List<Article> getAllBySellerId(int sellerId);

    List<Article> search(ArticleSearchDto searchParams);

    Article create(ArticleCreateDto articleToCreate);

    Article update(ArticleDetailDto articleToUpdate);
}
