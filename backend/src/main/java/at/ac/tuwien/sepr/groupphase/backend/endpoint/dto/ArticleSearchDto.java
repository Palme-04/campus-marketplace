package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

public record ArticleSearchDto(
    String searchTerm,
    ArticleCategory[] categories,
    int minPrice,
    int maxPrice,
    int id
) {
}

