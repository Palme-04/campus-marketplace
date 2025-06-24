package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleListDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleSearchDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleSearchResultDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleSearchResultListDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleStatus;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PaymentDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserStatus;
import at.ac.tuwien.sepr.groupphase.backend.entity.Article;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.repository.AccountJdbcDao;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArticleDao;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArticleImageDao;
import at.ac.tuwien.sepr.groupphase.backend.repository.PaymentJdbcDao;
import at.ac.tuwien.sepr.groupphase.backend.repository.impl.PaymentJdbcDaoImpl;
import at.ac.tuwien.sepr.groupphase.backend.service.ArticleImageService;
import at.ac.tuwien.sepr.groupphase.backend.service.ArticleService;
import at.ac.tuwien.sepr.groupphase.backend.service.ArticleValidator;
import org.springframework.security.access.AccessDeniedException;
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
    private final PaymentJdbcDao paymentJdbcDao;

    public ArticleServiceImpl(ArticleDao articleJdbcDao, ArticleImageDao articleImageDao, ArticleImageService articleImageService, ArticleValidator validator, AccountJdbcDao accountJdbcDao,
                              ArticleValidator articleValidator, PaymentJdbcDao paymentJdbcDao) {
        this.articleDao = articleJdbcDao;
        this.articleImageDao = articleImageDao;
        this.articleImageService = articleImageService;
        this.validator = validator;
        this.accountJdbcDao = accountJdbcDao;
        this.articleValidator = articleValidator;
        this.paymentJdbcDao = paymentJdbcDao;
    }

    @Override
    public int createArticle(ArticleCreateDto dto, int userId) {
        ApplicationUserDetailDto user = accountJdbcDao.getById(userId);
        if (user.status() != UserStatus.ACTIVE) {
            throw new AccessDeniedException("Your account is limited and you cannot create new articles.");
        }

        validator.validate(dto);

        var now = LocalDateTime.now();
        var status = ArticleStatus.AVAILABLE;

        return articleDao.create(dto.title(), dto.description(), dto.price(), now, status, dto.category(), userId);
    }

    @Override
    public List<Article> getAllArticles() {
        return articleDao.getAll(true);
    }

    @Override
    public int createArticleWithImages(ArticleCreateDto dto, int userId, List<MultipartFile> images) throws IOException {
        ApplicationUserDetailDto user = accountJdbcDao.getById(userId);
        if (user.status() != UserStatus.ACTIVE) {
            throw new AccessDeniedException("Your account is limited and you cannot create new articles.");
        }

        validator.validate(dto);
        var now = LocalDateTime.now();

        int articleId = articleDao.create(dto.title(), dto.description(), dto.price(), now, ArticleStatus.AVAILABLE, dto.category(), userId);

        if (images != null && !images.isEmpty()) {
            List<String> filenames = articleImageService.saveImages(articleId, images.stream().limit(5).toList());
            for (String filename : filenames) {
                articleImageDao.save(articleId, filename);
            }
        }

        return articleId;
    }

    @Override
    public List<ArticleListDto> getAllArticlesWithImages(boolean includeInactiveUsers) {

        List<Article> articles = articleDao.getAll(includeInactiveUsers);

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
    public List<ArticleListDto> getAllArticlesWithImages(int userId) {
        List<Article> articles = articleDao.getAllFromUser(userId);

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
    public List<ArticleListDto> getAllPurchasedArticlesWithImages(int userId) {
        List<Article> articles = articleDao.getAllPurchasedByUser(userId);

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
    public ArticleSearchResultListDto searchArticles(ArticleSearchDto searchParams, boolean includeInactiveUsers) {
        articleValidator.validateSearch(searchParams);
        ArticleSearchResultDto articles = articleDao.search(searchParams, includeInactiveUsers);

        List<ArticleListDto> articleList = articles.getArticles().stream().map(article -> new ArticleListDto(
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

        return new ArticleSearchResultListDto(articleList, articles.getTotalCount());
    }

    @Override
    public void updateArticleWithImages(ArticleUpdateDto dto, int userId, List<MultipartFile> images, List<String> deleteImages) throws IOException {
        Article existing = articleDao.getById(dto.id());
        if (existing == null) {
            throw new NotFoundException("Article not found with id: " + dto.id());
        }
        if (existing.sellerId() != userId) {
            throw new AccessDeniedException("You are not allowed to update this article");
        }

        validator.validate(dto);

        articleDao.update(dto);

        if (deleteImages != null && !deleteImages.isEmpty()) {
            for (String filename : deleteImages) {
                articleImageService.deleteImage(filename);
                articleImageDao.deleteByFilename(filename);
            }
        }

        if (images != null && !images.isEmpty()) {
            List<String> filenames = articleImageService.saveImages(dto.id(), images.stream().limit(5).toList());
            for (String filename : filenames) {
                articleImageDao.save(dto.id(), filename);
            }
        }
    }

    @Override
    public void deleteArticleById(int articleId, int userId) throws IOException {
        Article article = articleDao.getById(articleId);
        if (article == null) {
            throw new NotFoundException("Article not found");
        }
        if (article.sellerId() != userId) {
            throw new AccessDeniedException("You are not allowed to delete this article");
        }

        List<String> imageFilenames = articleImageDao.findByArticleId(articleId);

        for (String filename : imageFilenames) {
            articleImageService.deleteImage(filename);
        }

        articleDao.deleteById(articleId);
    }

    @Override
    public void adminDeleteArticlebyId(int id) throws IOException {
        Article article = articleDao.getById(id);
        if (article == null) {
            throw new NotFoundException("Article not found");
        }

        List<String> imageFilenames = articleImageDao.findByArticleId(id);

        for (String filename : imageFilenames) {
            articleImageService.deleteImage(filename);
        }

        articleDao.deleteById(id);
    }

}
