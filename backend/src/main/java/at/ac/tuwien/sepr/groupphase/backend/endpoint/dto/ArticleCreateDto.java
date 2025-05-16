package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

public record ArticleCreateDto(
    String title,
    String description,
    Double price,
    ArticleCategory category,
    byte[][] imageFiles
) {}



