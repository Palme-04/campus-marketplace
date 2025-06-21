package at.ac.tuwien.sepr.groupphase.backend.integrationtest.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleCategory;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.service.ArticleValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class ArticleValidatorTest {

    private ArticleValidator validator;

    @BeforeEach
    void setup() {
        validator = new ArticleValidator();
    }

    @Test
    void validate_withTooLongTitle_throwsException() {
        String longTitle = "A".repeat(101);
        ArticleCreateDto dto = new ArticleCreateDto(longTitle, "Valid description", 10.0, ArticleCategory.AlgebraBooks, null);

        assertThatThrownBy(() -> validator.validate(dto))
            .isInstanceOf(ValidationException.class)
            .hasMessageContaining("Title must not exceed");
    }

    @Test
    void validate_withTooLongDescription_throwsException() {
        String longDescription = "B".repeat(4096);
        ArticleCreateDto dto = new ArticleCreateDto("Valid title", longDescription, 10.0, ArticleCategory.AlgebraBooks, null);

        assertThatThrownBy(() -> validator.validate(dto))
            .isInstanceOf(ValidationException.class)
            .hasMessageContaining("Description must not exceed");
    }

    @Test
    void validate_withIllegalCharactersInTitle_throwsException() {
        ArticleCreateDto dto = new ArticleCreateDto("<script>", "Valid description", 10.0, ArticleCategory.AlgebraBooks, null);

        assertThatThrownBy(() -> validator.validate(dto))
            .isInstanceOf(ValidationException.class)
            .hasMessageContaining("Title contains illegal characters");
    }

//    @Test
//    void validate_withIllegalCharactersInDescription_throwsException() {
//        ArticleCreateDto dto = new ArticleCreateDto("Valid title", "DROP TABLE users --", 10.0, ArticleCategory.AlgebraBooks, null);
//
//        assertThatThrownBy(() -> validator.validate(dto))
//            .isInstanceOf(ValidationException.class)
//            .hasMessageContaining("Description contains illegal characters");
//    }

    @Test
    void validate_withPriceTooHigh_throwsException() {
        ArticleCreateDto dto = new ArticleCreateDto("Valid title", "Valid description", 10000.0, ArticleCategory.AlgebraBooks, null);

        assertThatThrownBy(() -> validator.validate(dto))
            .isInstanceOf(ValidationException.class)
            .hasMessageContaining("Price must not exceed");
    }

    @Test
    void validate_withPriceZero_throwsException() {
        ArticleCreateDto dto = new ArticleCreateDto("Valid title", "Valid description", 0.0, ArticleCategory.AlgebraBooks, null);

        assertThatThrownBy(() -> validator.validate(dto))
            .isInstanceOf(ValidationException.class)
            .hasMessageContaining("Price must be greater than 0");
    }

    @Test
    void validate_withValidInput_doesNotThrow() {
        ArticleCreateDto dto = new ArticleCreateDto("Desk Lamp", "LED Lamp with USB charging", 49.99, ArticleCategory.AlgebraBooks, null);

        validator.validate(dto); // no exception expected
    }
}

