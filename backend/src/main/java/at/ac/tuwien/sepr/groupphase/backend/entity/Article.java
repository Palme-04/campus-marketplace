package at.ac.tuwien.sepr.groupphase.backend.entity;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleCategories;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleStatus;

import java.time.LocalDateTime;

public record Article(
    int id,
    String title,
    String description,
    double price,
    LocalDateTime createdAt,
    ArticleStatus status,
    ArticleCategories category,
    int sellerId
) {
}
