package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleCreateDto;

import java.time.LocalDateTime;

public interface ArticleJdbcDao {
    int create(ArticleCreateDto dto, int ownerId, LocalDateTime createdAt);
}
