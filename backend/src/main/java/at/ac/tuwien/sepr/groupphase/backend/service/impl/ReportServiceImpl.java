package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleListDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleSearchDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleSearchResultDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleSearchResultListDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportListEntryDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportSearchDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportSearchResultDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportSingleUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportStatus;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ChatMessage;
import at.ac.tuwien.sepr.groupphase.backend.repository.ReportDao;
import at.ac.tuwien.sepr.groupphase.backend.service.ReportService;
import at.ac.tuwien.sepr.groupphase.backend.service.ReportValidator;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReportServiceImpl implements ReportService {
    private final ReportDao dao;
    private final ReportValidator validator;

    public ReportServiceImpl(ReportDao dao, ReportValidator validator) {
        this.dao = dao;
        this.validator = validator;
    }

    @Override
    public List<ReportListEntryDto> getAllReports() {
        return dao.getAllReports();
    }

    @Override
    public void updateReportStatus(ReportUpdateDto dto) {
        dao.updateStatus(dto);
    }

    @Override
    public void updateReportStatusById(ReportSingleUpdateDto dto) {
        dao.updateStatusById(dto);
    }

    @Override
    public int createReport(ReportCreateDto dto) {
        validator.validateCreate(dto);

        ReportCreateDto toCreate = new ReportCreateDto(
            dto.reportedId(),
            dto.reporterId(),
            dto.reportMessage(),
            ReportStatus.PENDING,
            LocalDateTime.now(),
            dto.chatId(),
            dto.violationInappropriateContent(),
            dto.violationFraudulentActivity(),
            dto.violationHarassmentSpam(),
            dto.violationProhibitedItems(),
            dto.articleId()
        );

        return dao.create(toCreate);
    }

    @Override
    public List<ReportDetailDto> getReportsForUser(int reportedId) {
        return dao.getReportsByReportedId(reportedId);
    }

    @Override
    public List<ChatMessage> getLastMessagesForReport(int reportId) {
        return dao.findLastMessagesByReportId(reportId, 10);
    }


    @Override
    public ReportSearchResultDto search(ReportSearchDto searchParams) {
        ReportSearchResultDto articles = dao.search(searchParams);

        return articles;
    }

}
