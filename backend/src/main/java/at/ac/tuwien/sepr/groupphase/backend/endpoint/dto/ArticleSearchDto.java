package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import java.time.LocalDateTime;

public record ArticleSearchDto(
    String searchTerm,
    ArticleCategories[] categories,
    int minPrice,
    int maxPrice,
    int id
) {
}
