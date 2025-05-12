package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleStatus;
import at.ac.tuwien.sepr.groupphase.backend.entity.Article;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArticleDao;
import at.ac.tuwien.sepr.groupphase.backend.service.ArticleService;
import at.ac.tuwien.sepr.groupphase.backend.service.ArticleValidator;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ArticleServiceImpl implements ArticleService {

    private final ArticleDao articleDao;
    private final ArticleValidator validator;

    public ArticleServiceImpl(ArticleDao articleJdbcDao, ArticleValidator validator) {
        this.articleDao = articleJdbcDao;
        this.validator = validator;
    }

    @Override
    public int createArticle(ArticleCreateDto dto, int userId) {
        validator.validate(dto);

        var now = LocalDateTime.now();
        var status = ArticleStatus.AVAILABLE;

        return articleDao.create(dto.title(), dto.description(), dto.price(), now, status, userId);
    }

    @Override
    public List<Article> getAllArticles() {
        return articleDao.getAll();
    }

}
