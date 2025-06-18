package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import java.util.List;

public record ReportListEntryDto(
    int reportedId,
    long reportCount,
    ReportStatus status,
    List<String> violations,
    List<Integer> reportedArticleIds
) {
}
