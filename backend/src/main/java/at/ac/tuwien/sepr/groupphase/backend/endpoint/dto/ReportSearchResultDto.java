package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.entity.Report;

import java.util.List;

public class ReportSearchResultDto {
    private List<Report> reports;
    private int totalCount;

    public ReportSearchResultDto(List<Report> reports, int totalCount) {
        this.reports = reports;
        this.totalCount = totalCount;
    }

    public List<Report> getReports() {
        return reports;
    }

    public int getTotalCount() {
        return totalCount;
    }

}
