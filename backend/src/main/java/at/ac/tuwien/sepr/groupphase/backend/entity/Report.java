package at.ac.tuwien.sepr.groupphase.backend.entity;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportStatus;

import java.time.LocalDateTime;

public record Report(
     int id,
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

