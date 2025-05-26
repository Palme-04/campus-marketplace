package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

public record ReportSingleUpdateDto(
    int id,
    ReportStatus status
) {
}
