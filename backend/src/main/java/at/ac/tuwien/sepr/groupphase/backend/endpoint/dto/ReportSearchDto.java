package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

public record ReportSearchDto(
    boolean onlyShowUnresolved,
    boolean newestFirst,
    boolean onlyShowIfInappropriateContent,
    boolean onlyShowIfFraudulentActivity,
    boolean onlyShowIfHarassment,
    boolean onlyShowIfProhibitedItems,
    int page,
    int pageSize
) {}
