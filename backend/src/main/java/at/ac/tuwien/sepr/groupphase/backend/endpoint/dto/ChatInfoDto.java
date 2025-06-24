package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

public record ChatInfoDto(
    Long articleId,
    Double articlePrice,
    Long sellerId,
    Long buyerId
) {}
