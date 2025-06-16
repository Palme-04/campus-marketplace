package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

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
) {
}
