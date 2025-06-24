package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import java.util.List;

public record ArticleUpdateRestDto(
    String title,
    String description,
    Double price,
    ArticleCategory category,
    ArticleStatus status,
    List<String> imageFilenames
) {
    public ArticleUpdateDto toUpdateDtoWithId(int id) {
        return new ArticleUpdateDto(id, title, description, price, category, status, imageFilenames);
    }
}
