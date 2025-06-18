package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

public record ReportDetailDto(
    int id,
    int reporterId,
    String reportMessage,
    ReportStatus status,
    java.time.LocalDateTime createdAt,
    Long chatId,
    java.util.List<String> violations,
    Integer articleId
) {
}
