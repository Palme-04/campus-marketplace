package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import java.math.BigDecimal;

public record ArticleCreateDto(
    String title,
    String description,
    BigDecimal price
) {}
