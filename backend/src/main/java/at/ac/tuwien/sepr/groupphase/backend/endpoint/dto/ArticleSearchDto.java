package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

public record ArticleSearchDto(
    String searchTerm,
    ArticleCategory[] categories,
    double minPrice,
    double maxPrice,
    int page,
    int pageSize,
    String sortBy,
    String sortOrder,
    boolean doNotShowSold,
    int sellerId,
    boolean filterBySeller
) {
}

