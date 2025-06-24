package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportListEntryDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportSearchDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportSearchResultDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportSingleUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ChatMessage;

import java.util.List;

public interface ReportService {

    List<ReportListEntryDto> getAllReports();

    void updateReportStatus(ReportUpdateDto dto);

    int createReport(ReportCreateDto dto);

    List<ReportDetailDto> getReportsForUser(int reportedId);

    void updateReportStatusById(ReportSingleUpdateDto dto);

    List<ChatMessage> getLastMessagesForReport(int reportId);

    public ReportSearchResultDto search(ReportSearchDto searchParams);

}
