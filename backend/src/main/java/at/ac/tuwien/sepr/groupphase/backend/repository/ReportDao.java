package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportListEntryDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportSearchDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportSearchResultDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportSingleUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ChatMessage;

import java.util.List;

public interface ReportDao {

    List<ReportListEntryDto> getAllReports();

    void updateStatus(ReportUpdateDto reportUpdateDto);

    int create(ReportCreateDto reportToCreate);

    List<ReportDetailDto> getReportsByReportedId(int reportedId);

    void updateStatusById(ReportSingleUpdateDto dto);

    List<ChatMessage> findLastMessagesByReportId(int reportId, int limit);

    ReportSearchResultDto search(ReportSearchDto searchParams);

}
