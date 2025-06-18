package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import java.time.LocalDateTime;

public record ReportCreateDto(
    int reportedId,
    int reporterId,
    String reportMessage,
    ReportStatus status,
    LocalDateTime createdAt,
    Long chatId,
    boolean violationInappropriateContent,
    boolean violationFraudulentActivity,
    boolean violationHarassmentSpam,
    boolean violationProhibitedItems,
    Integer articleId
) {
}
