package at.ac.tuwien.sepr.groupphase.backend.integrationtest.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.*;
import at.ac.tuwien.sepr.groupphase.backend.entity.Article;
import at.ac.tuwien.sepr.groupphase.backend.service.ArticleService;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;


@ActiveProfiles({"test", "datagen"})
@SpringBootTest
@Transactional
@Sql(scripts = "/sql/insertData.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
public class ArticleServiceTest {

    @Autowired
    private ArticleService articleService;

    private ArticleCreateDto sampleArticle;

    private static final Logger log = LoggerFactory.getLogger(ArticleServiceTest.class);


    @BeforeEach
    void setUp() {
        Assertions.setMaxStackTraceElementsDisplayed(1000);
        sampleArticle = new ArticleCreateDto(
            "Test Article",
            "This is a test description",
            29.99,
            ArticleCategory.LectureScriptCopies,
            null
        );
    }


    @Test
    void searchArticles_rejectsInvalidSearchTermsCorrectly() {
        ArticleCategory[] categories = new ArticleCategory[]{ArticleCategory.AlgebraBooks, ArticleCategory.LectureScriptCopies};

        // Search term is too long
        ArticleSearchDto searchDto = new ArticleSearchDto(
            "Lorem ipsum dolor sit amet, consetetur sadipscing elitr, sed diam nonumy eirmod tempor invidunt ut labore et dolore magna aliquyam erat, sed diam voluptua. At vero eos et accusam et justo duo dolores et ea rebum. Stet clita kasd gubergren, no sea takimata sanctus est Lorem ipsum dolor sit amet. Lorem ipsum dolor sit amet, consetetur sadipscing elitr, sed diam nonumy eirmod tempor invidunt ut labore et dolore magna aliquyam erat, sed diam voluptua. At vero eos et accusam et justo duo dolores et ea rebum. Stet clita kasd gubergren, no sea takimata sanctus est Lorem ipsum dolor sit amet. Lorem ipsum dolor sit amet, consetetur sadipscing elitr, sed diam nonumy eirmod tempor invidunt ut labore et dolore magna aliquyam erat, sed diam voluptua. At vero eos et accusam et justo duo dolores et ea rebum. Stet clita kasd gubergren, no sea takimata sanctus est Lorem ipsum dolor sit amet.  \n" +
                "\n" +
                "Duis autem vel eum iriure dolor in hendrerit in vulputate velit esse molestie consequat, vel illum dolore eu feugiat nulla facilisis at vero eros et accumsan et iusto odio dignissim qui blandit praesent luptatum zzril delenit augue duis dolore te feugait nulla facilisi. Lorem ipsum dolor sit amet, consectetuer adipiscing elit, sed diam nonummy nibh euismod tincidunt ut laoreet dolore magna aliquam erat volutpat.  \n" +
                "\n" +
                "Ut wisi enim ad minim veniam, quis nostrud exerci tation ullamcorper suscipit lobortis nisl ut aliquip ex ea commodo consequat. Duis autem vel eum iriure dolor in hendrerit in vulputate velit esse molestie consequat, vel illum dolore eu feugiat nulla facilisis at vero eros et accumsan et iusto odio dignissim qui blandit praesent luptatum zzril delenit augue duis dolore te feugait nulla facilisi.  \n" +
                "\n" +
                "Nam liber tempor cum soluta nobis eleifend option congue nihil imperdiet doming id quod mazim placerat facer possim assum. Lorem ipsum dolor sit amet, consectetuer adipiscing elit, sed diam nonummy nibh euismod tincidunt ut laoreet dolore magna aliquam erat volutpat. Ut wisi enim ad minim veniam, quis nostrud exerci tation ullamcorper suscipit lobortis nisl ut aliquip ex ea commodo consequat.  \n" +
                "\n" +
                "Duis autem vel eum iriure dolor in hendrerit in vulputate velit esse molestie consequat, vel illum dolore eu feugiat nulla facilisis.   \n" +
                "\n" +
                "At vero eos et accusam et justo duo dolores et ea rebum. Stet clita kasd gubergren, no sea takimata sanctus est Lorem ipsum dolor sit amet. Lorem ipsum dolor sit amet, consetetur sadipscing elitr, sed diam nonumy eirmod tempor invidunt ut labore et dolore magna aliquyam erat, sed diam voluptua. At vero eos et accusam et justo duo dolores et ea rebum. Stet clita kasd gubergren, no sea takimata sanctus est Lorem ipsum dolor sit amet. Lorem ipsum dolor sit amet, consetetur sadipscing elitr, At accusam aliquyam diam diam dolore dolores duo eirmod eos erat, et nonumy sed tempor et et invidunt justo labore Stet clita ea et gubergren, kasd magna no rebum. sanctus sea sed takimata ut vero voluptua. est Lorem ipsum dolor sit amet. Lorem ipsum dolor sit amet, consetetur sadipscing elitr, sed diam nonumy eirmod tempor invidunt ut labore et dolore magna aliquyam erat.  \n" +
                "\n" +
                "Consetetur sadipscing elitr, sed diam nonumy eirmod tempor invidunt ut labore et dolore magna aliquyam erat, sed diam voluptua. At vero eos et accusam et justo duo dolores et ea rebum. Stet clita kasd gubergren, no sea takimata sanctus est Lorem ipsum dolor sit amet. Lorem ipsum dolor sit amet, consetetur sadipscing elitr, sed diam nonumy eirmod tempor invidunt ut labore et dolore magna aliquyam erat, sed diam voluptua. At vero eos et accusam et justo duo dolores et ea rebum. Stet clita kasd gubergren, no sea takimata sanctus est Lorem ipsum dolor sit amet. Lorem ipsum dolor sit amet, consetetur sadipscing elitr, sed diam nonumy eirmod tempor invidunt ut labore et dolore magna aliquyam erat, sed diam voluptua. At vero eos et accusam et justo duo dolores et ea rebum. Stet clita kasd gubergren, no sea takimata sanctus.  \n" +
                "\n" +
                "Lorem ipsum dolor sit amet, consetetur sadipscing elitr, sed diam nonumy eirmod tempor invidunt ut labore et dolore magna aliquyam erat, sed diam voluptua. At vero eos et accusam et justo duo dolores et ea rebum. Stet clita kasd gubergren, no sea takimata sanctus est Lorem ipsum dolor sit amet. Lorem ipsum dolor sit amet, consetetur sadipscing elitr, sed diam nonumy eirmod tempor invidunt ut labore et dolore magna aliquyam erat, sed diam voluptua. At vero eos et accusam et justo duo dolores et ea rebum. Stet clita kasd gubergren, no sea takimata sanctus est Lorem ipsum dolor sit amet. Lorem ipsum dolor sit amet, consetetur sadipscing elitr, sed diam nonumy eirmod tempor invidunt ut labore et dolore magna aliquyam erat, sed diam voluptua. At vero eos et accusam et justo duo dolores et ea rebum. Stet clita kasd gubergren, no sea takimata sanctus est Lorem ipsum dolor sit amet.  \n" +
                "\n" +
                "Duis autem vel eum iriure dolor in hendrerit in vulputate velit esse molestie consequat, vel illum dolore eu feugiat nulla facilisis at vero eros et accumsan et iusto odio dignissim qui blandit praesent luptatum zzril delenit augue duis dolore te feugait nulla facilisi. Lorem ipsum dolor sit amet, consectetuer adipiscing elit, sed diam nonummy nibh euismod tincidunt ut laoreet dolore magna aliquam erat volutpat.  \n" +
                "\n" +
                "Ut wisi enim ad minim veniam, quis nostrud exerci tation ullamcorper suscipit lobortis nisl ut aliquip ex ea commodo consequat. Duis autem vel eum iriure dolor in hendrerit in vulputate velit esse molestie consequat, vel illum dolore eu feugiat nulla facilisis at vero eros et accumsan et iusto odio dignissim qui blandit praesent luptatum zzril delenit augue duis dolore te feugait nulla facilisi.  \n" +
                "\n" +
                "Nam liber tempor cum soluta nobis eleifend option congue nihil imperdiet doming id quod mazim placerat facer possim assum. Lorem ipsum dolor sit amet, consectetuer adipiscing elit, sed diam nonummy nibh euismod tincidunt ut laoreet dolore magna aliquam erat volutpat. Ut wisi enim ad minim veniam, quis nostrud exerci tation ullamcorper suscipit lobortis nisl ut aliquip ex ea commodo consequat.  \n" +
                "\n" +
                "Duis autem vel eum iriure dolor in",
            categories,
            10,
            1000, 0, 0, "created_at", "desc", false, 213, false
        );

        Exception exception = null;
        try{
            articleService.searchArticles(searchDto, true);
        } catch (Exception e){
            exception = e;
        }
        assertThat(exception).isNotEqualTo(null);
        assertThat(exception.getMessage()).endsWith("Search term is too long");


        //Minimum price cannot be negative
        searchDto = new ArticleSearchDto(
            "lamp",
            categories,
            -50,
            1000, 0, 0, "created_at", "desc", false, 213, false
        );

        exception = null;
        try{
            articleService.searchArticles(searchDto, true);
        } catch (Exception e){
            exception = e;
        }
        assertThat(exception).isNotEqualTo(null);
        assertThat(exception.getMessage()).endsWith("Minimum price cannot be negative");


        //Maximum price cannot be negative
        searchDto = new ArticleSearchDto(
            "lamp",
            categories,
            -1,
            -50, 0, 0, "created_at", "desc", false, 213, false
        );

        exception = null;
        try{
            articleService.searchArticles(searchDto, true);
        } catch (Exception e){
            exception = e;
        }
        assertThat(exception).isNotEqualTo(null);
        assertThat(exception.getMessage()).endsWith("Maximum price cannot be negative");


        //Minimum price cannot be greater than maximum price
        searchDto = new ArticleSearchDto(
            "lamp",
            categories,
            80,
            0, 0, 0, "created_at", "desc", false, 213, false
        );

        exception = null;
        try{
            articleService.searchArticles(searchDto, true);
        } catch (Exception e){
            exception = e;
        }
        assertThat(exception).isNotEqualTo(null);
        assertThat(exception.getMessage()).endsWith("Minimum price cannot be greater than maximum price");
    }

    @Test
    void searchArticles_returnsCorrectAmountOfArticles() {
        ArticleListDto expectedArticle = new ArticleListDto(
            -1,
            "Analysis 1 Mitschrift",
            "Enthält alle Vorlesungsinhalte und Übungen.",
            9.99,
            LocalDateTime.of(2025, 5, 10, 12, 0, 0),
            ArticleStatus.AVAILABLE,
            ArticleCategory.LectureScriptCopies,
            -4,
            new ArrayList<>()
        );

        // Search for "Mitschrift" in LectureScriptCopies category
        ArticleCategory[] categories = new ArticleCategory[]{ArticleCategory.LectureScriptCopies};
        ArticleSearchDto searchDto = new ArticleSearchDto(
            "Mitschrift",
            categories,
            0,
            100, 0, 0, "created_at", "desc", false, 213, false
        );

        Exception exception = null;
        try {
            ArticleSearchResultListDto result = articleService.searchArticles(searchDto, true);
            List<ArticleListDto> articles = result.getArticles();
            assertThat(articles).contains(expectedArticle);
        } catch (Exception e) {
            exception = e;
        }
        assertThat(exception).isNull();

        // Search without filters, should return all 10 articles
        searchDto = new ArticleSearchDto(
            null,
            new ArticleCategory[]{},
            -1,
            -1, 0, 0, "created_at", "desc", false, 213, false
        );

        exception = null;
        try {
            ArticleSearchResultListDto result = articleService.searchArticles(searchDto, true);
            List<ArticleListDto> articles = result.getArticles();
            assertThat(articles).hasSize(21);
        } catch (Exception e) {
            exception = e;
        }
        assertThat(exception).isNull();
    }


    @Test
    void createArticle_createsArticleSuccessfully() {
        int articleId = articleService.createArticle(sampleArticle, -8);
        assertThat(articleId).isGreaterThan(0);

        var fetchedArticle = articleService.getArticleById(articleId);
        assertThat(fetchedArticle.title()).isEqualTo(sampleArticle.title());
        assertThat(fetchedArticle.description()).isEqualTo(sampleArticle.description());
    }

    @Test
    void createArticle_withInvalidData_throwsException() {
        ArticleCreateDto invalidDto = new ArticleCreateDto("", "", -5.0, null, null);

        Exception exception = null;
        try {
            articleService.createArticle(invalidDto, -8);
        } catch (Exception e) {
            exception = e;
        }

        assertThat(exception).isNotNull();
        assertThat(exception.getMessage()).contains("Title must not be empty");
    }

    @Test
    void deleteArticleByOtherUser_throwsAccessDenied() {
        Exception exception = null;
        try {
            articleService.deleteArticleById(-6, 999);
        } catch (Exception e) {
            exception = e;
        }

        assertThat(exception).isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void getAllArticlesWithImages_returnsExpectedArticles() {
        var articles = articleService.getAllArticlesWithImages(true);
        assertThat(articles).isNotEmpty();
    }

    @Test
    void createArticleWithImages_savesImagesSuccessfully() throws IOException {
        byte[] validPng = Base64.getDecoder().decode(
            "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADElEQVR4nGMAAQAABQABDQottAAAAABJRU5ErkJggg=="
        );

        MockMultipartFile image = new MockMultipartFile(
            "images",
            "test.png",
            "image/png",
            validPng
        );

        int userId = -8;
        int articleId = articleService.createArticleWithImages(sampleArticle, userId, List.of(image));

        ArticleDetailDto created = articleService.getArticleById(articleId);
        assertThat(created.imageFilenames()).isNotEmpty();
        assertThat(created.imageFilenames().getFirst()).endsWith(".png");
    }

    @Test
    void getAllArticles_returnsAllArticles() {
        List<Article> articles = articleService.getAllArticles();
        assertThat(articles).isNotEmpty();
        assertThat(articles).anyMatch(a -> a.title().equals("Betriebssysteme Skriptum"));
    }

    @Test
    void getAllArticlesWithImagesByUser_returnsCorrectSubset() {
        int userId = -8;
        List<ArticleListDto> userArticles = articleService.getAllArticlesWithImages(userId);
        assertThat(userArticles).isNotEmpty();
        assertThat(userArticles).allMatch(a -> a.sellerId() == userId);
    }

    @Test
    void getArticleById_returnsCorrectArticleDetails() {
        ArticleDetailDto article = articleService.getArticleById(-6);
        assertThat(article.title()).isEqualTo("Betriebssysteme Skriptum");
        assertThat(article.description()).contains("Skriptum mit Theorie und Übungen.");
        assertThat(article.seller().id()).isEqualTo(-6);
    }

    @Test
    void deleteArticleById_removesArticleSuccessfully() throws IOException {
        int articleId = -6;
        articleService.deleteArticleById(articleId, -6);

        Exception exception = null;
        try {
            articleService.getArticleById(articleId);
        } catch (Exception e) {
            exception = e;
        }

        assertThat(exception).isInstanceOf(RuntimeException.class);
    }

    @Test
    void deleteArticleById_notFound_throwsException() {
        Exception exception = null;
        try {
            articleService.deleteArticleById(99999, -8);
        } catch (Exception e) {
            exception = e;
        }
        assertThat(exception).isNotNull();
        assertThat(exception.getMessage()).contains("No article found with id: 99999");
    }

    @Test
    void updateArticleWithImages_updatesImagesSuccessfully() throws IOException {
        int articleId = -6;
        int userId = -6;

        byte[] pngData = Base64.getDecoder().decode(
            "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADElEQVR4nGMAAQAABQABDQottAAAAABJRU5ErkJggg=="
        );
        MockMultipartFile newImage = new MockMultipartFile("images", "newImage.png", "image/png", pngData);

        ArticleDetailDto beforeUpdate = articleService.getArticleById(articleId);
        List<String> oldImages = beforeUpdate.imageFilenames();

        ArticleUpdateDto updateDto = new ArticleUpdateDto(
            articleId,
            "Updated Title",
            "Updated Description",
            49.99,
            ArticleCategory.AlgebraBooks,
            ArticleStatus.RESERVED,
            List.of("newImage.png")
        );

        articleService.updateArticleWithImages(updateDto, userId, List.of(newImage), oldImages);

        ArticleDetailDto afterUpdate = articleService.getArticleById(articleId);
        List<String> updatedImages = afterUpdate.imageFilenames();

        assertThat(updatedImages).hasSize(1);
        assertThat(updatedImages.getFirst()).contains("newImage.png");
        if (!oldImages.isEmpty()) {
            assertThat(updatedImages).doesNotContainAnyElementsOf(oldImages);
        }
    }

    @Test
    void updateArticleWithImages_byWrongUser_throwsAccessDenied() {
        int articleId = -6;
        int wrongUserId = 999;

        ArticleUpdateDto updateDto = new ArticleUpdateDto(
            articleId,
            "Should Fail",
            "Invalid update attempt",
            10.0,
            ArticleCategory.AlgebraBooks,
            ArticleStatus.AVAILABLE,
            List.of()
        );

        Exception exception = null;
        try {
            articleService.updateArticleWithImages(updateDto, wrongUserId, List.of(), List.of());
        } catch (Exception e) {
            exception = e;
        }

        assertThat(exception).isInstanceOf(AccessDeniedException.class);
    }


}
