package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ArticleListDto(
    int id,
    String title,
    String description,
    Double price,
    LocalDateTime createdAt,
    ArticleStatus status,
    ArticleCategory category,
    int sellerId,
    List<String> imageFilenames
) {}
