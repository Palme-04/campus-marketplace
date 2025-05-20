package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

public record ReportListEntryDto(
    int reportedId,
    long reportCount,
    ReportStatus status,
    java.util.List<Integer> violations) {
}
