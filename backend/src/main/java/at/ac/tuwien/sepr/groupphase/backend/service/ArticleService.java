package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleCreateDto;

public interface ArticleService {

    int createArticle(ArticleCreateDto dto, int userId);

}
