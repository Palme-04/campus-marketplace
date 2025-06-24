package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import java.util.List;

public record ArticleUpdateDto(
    int id,
    String title,
    String description,
    Double price,
    ArticleCategory category,
    ArticleStatus status,
    List<String> imageFilenames
) {
}
