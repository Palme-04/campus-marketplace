package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

public record ReportUpdateDto(
    int reportedId,
    ReportStatus status
) {
}
