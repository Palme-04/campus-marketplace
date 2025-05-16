package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

public record ArticleSearchDto(
    String searchTerm,
    ArticleCategories[] categories,
    int minPrice,
    int maxPrice,
    int id
) {
}

