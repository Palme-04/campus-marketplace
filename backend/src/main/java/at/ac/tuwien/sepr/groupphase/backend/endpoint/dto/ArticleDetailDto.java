package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import java.time.LocalDateTime;

public record ArticleDetailDto(
    int id,
    String title,
    String description,
    Double price,
    LocalDateTime createdAt,
    ArticleStatus status,
    byte[][] imageFiles,
    ArticleCategories category,
    ApplicationUserDetailDto seller
) {}
