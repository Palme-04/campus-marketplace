package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

public record ChatOverviewDto(
    Long chatId,
    Long articleId,
    String articleTitle,
    Long conversationPartnerId,
    String conversationPartnerUsername
) {}
