package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleListDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleSearchDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleStatus;
import at.ac.tuwien.sepr.groupphase.backend.entity.Article;
import at.ac.tuwien.sepr.groupphase.backend.repository.AccountJdbcDao;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArticleDao;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArticleImageDao;
import at.ac.tuwien.sepr.groupphase.backend.service.ArticleImageService;
import at.ac.tuwien.sepr.groupphase.backend.service.ArticleService;
import at.ac.tuwien.sepr.groupphase.backend.service.ArticleValidator;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ArticleServiceImpl implements ArticleService {

    private final ArticleDao articleDao;
    private final ArticleImageDao articleImageDao;
    private final ArticleImageService articleImageService;
    private final ArticleValidator validator;
    private final AccountJdbcDao accountJdbcDao;
    private final ArticleValidator articleValidator;

    public ArticleServiceImpl(ArticleDao articleJdbcDao, ArticleImageDao articleImageDao, ArticleImageService articleImageService, ArticleValidator validator, AccountJdbcDao accountJdbcDao,
                              ArticleValidator articleValidator) {
        this.articleDao = articleJdbcDao;
        this.articleImageDao = articleImageDao;
        this.articleImageService = articleImageService;
        this.validator = validator;
        this.accountJdbcDao = accountJdbcDao;
        this.articleValidator = articleValidator;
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

    @Override
    public int createArticleWithImages(ArticleCreateDto dto, int userId, List<MultipartFile> images) throws IOException {
        validator.validate(dto);
        var now = LocalDateTime.now();

        int articleId = articleDao.create(dto.title(), dto.description(), dto.price(), now, ArticleStatus.AVAILABLE, userId);

        if (images != null && !images.isEmpty()) {
            List<String> filenames = articleImageService.saveImages(articleId, images.stream().limit(5).toList());
            for (String filename : filenames) {
                articleImageDao.save(articleId, filename);
            }
        }

        return articleId;
    }

    @Override
    public List<ArticleListDto> getAllArticlesWithImages() {
        List<Article> articles = articleDao.getAll();

        return articles.stream().map(article -> new ArticleListDto(
            article.id(),
            article.title(),
            article.description(),
            article.price(),
            article.createdAt(),
            article.status(),
            article.category(),
            article.sellerId(),
            articleImageDao.findByArticleId(article.id())
        )).toList();
    }

    @Override
    public ArticleDetailDto getArticleById(int id) {
        Article a = articleDao.getById(id);
        ApplicationUserDetailDto seller = accountJdbcDao.getById(a.sellerId());

        List<String> imageFilenames = articleImageDao.findByArticleId(a.id());

        return new ArticleDetailDto(
          a.id(),
          a.title(),
          a.description(),
          a.price(),
          a.createdAt(),
          a.status(),
          a.category(),
          imageFilenames,
          seller
        );
    }

    @Override
    public List<ArticleListDto> searchArticles(ArticleSearchDto searchParams) {
        articleValidator.validateSearch(searchParams);
        List<Article> articles = articleDao.search(searchParams);

        return articles.stream().map(article -> new ArticleListDto(
            article.id(),
            article.title(),
            article.description(),
            article.price(),
            article.createdAt(),
            article.status(),
            article.category(),
            article.sellerId(),
            articleImageDao.findByArticleId(article.id())
        )).toList();
    }


}
