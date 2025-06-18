package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import java.time.LocalDateTime;

public record ReportCreateDto(
    int reportedId,
    int reporterId,
    String reportMessage,
    ReportStatus status,
    LocalDateTime createdAt,
    boolean violation1,
    boolean violation2,
    boolean violation3,
    boolean violation4,
    Long chatId
) {
}
