package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class ArticleValidator {
    public void validate(ArticleCreateDto request) {

        if (request.title() == null || request.title().isBlank()) {
            throw new ValidationException("Title must not be empty");
        }
        if (request.price() == null || request.price() <= 0) {
            throw new ValidationException("Price must be greater than 0");
        }
    }

    public void validate(ArticleUpdateDto request) {

        if (request.title() == null || request.title().isBlank()) {
            throw new ValidationException("Title must not be empty");
        }
        if (request.price() == null || request.price() <= 0) {
            throw new ValidationException("Price must be greater than 0");
        }
    }
}

