package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleSearchDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

@Component
public class ArticleValidator {

    private static final int MAX_TITLE_LENGTH = 100;
    private static final int MAX_DESCRIPTION_LENGTH = 4095;

    private static final Pattern ILLEGAL_CHARACTERS_PATTERN = Pattern.compile("[<>;]|(--)+");

    public void validate(ArticleCreateDto request) {
        validateTitle(request.title());
        validateDescription(request.description());
        validatePrice(request.price());
    }

    public void validate(ArticleUpdateDto request) {
        validateTitle(request.title());
        validateDescription(request.description());
        validatePrice(request.price());
    }

    public void validateSearch(ArticleSearchDto searchDto) {
        if (searchDto.searchTerm() != null && searchDto.searchTerm().length() > 255) {
            throw new ValidationException("Search term is too long");
        }

        if (searchDto.minPrice() < 0 && searchDto.minPrice() != -1) {
            throw new ValidationException("Minimum price cannot be negative");
        }

        if (searchDto.maxPrice() < 0 && searchDto.maxPrice() != -1) {
            throw new ValidationException("Maximum price cannot be negative");
        }

        if (searchDto.maxPrice() > -1 && searchDto.minPrice() > searchDto.maxPrice()) {
            throw new ValidationException("Minimum price cannot be greater than maximum price");
        }
    }

    private void validateTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new ValidationException("Title must not be empty");
        }
        if (title.length() > MAX_TITLE_LENGTH) {
            throw new ValidationException("Title must not exceed " + MAX_TITLE_LENGTH + " characters");
        }
//        if (containsIllegalCharacters(title)) {
//            throw new ValidationException("Title contains illegal characters");
//        }
    }

    private void validateDescription(String description) {
        if (description == null || description.isBlank()) {
            throw new ValidationException("Description must not be empty");
        }
        if (description.length() > MAX_DESCRIPTION_LENGTH) {
            throw new ValidationException("Description must not exceed " + MAX_DESCRIPTION_LENGTH + " characters");
        }
//        if (containsIllegalCharacters(description)) {
//            throw new ValidationException("Description contains illegal characters");
//        }
    }

    private static final double MAX_PRICE = 9999.99;

    private void validatePrice(Double price) {
        if (price == null || price <= 0) {
            throw new ValidationException("Price must be greater than 0");
        }
        if (price > MAX_PRICE) {
            throw new ValidationException("Price must not exceed " + MAX_PRICE);
        }
    }

    private boolean containsIllegalCharacters(String text) {
        return ILLEGAL_CHARACTERS_PATTERN.matcher(text).find();
    }
}
