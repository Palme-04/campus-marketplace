package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import java.time.LocalDateTime;

public record ArticleSearchDto(
    String searchTerm,
    double minPrice,
    double maxPrice,
    ArticleCategories category,
    Integer limit
) {
}
