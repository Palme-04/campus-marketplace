package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArticleJdbcDao;
import at.ac.tuwien.sepr.groupphase.backend.service.ArticleService;
import at.ac.tuwien.sepr.groupphase.backend.service.ArticleValidator;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ArticleServiceImpl implements ArticleService {

    private final ArticleJdbcDao articleJdbcDao;
    private final ArticleValidator validator;

    public ArticleServiceImpl(ArticleJdbcDao articleJdbcDao, ArticleValidator validator) {
        this.articleJdbcDao = articleJdbcDao;
        this.validator = validator;
    }

    @Override
    public int createArticle(ArticleCreateDto dto, int userId) {
        validator.validate(dto);
        return articleJdbcDao.create(dto, userId, LocalDateTime.now());
    }
}
