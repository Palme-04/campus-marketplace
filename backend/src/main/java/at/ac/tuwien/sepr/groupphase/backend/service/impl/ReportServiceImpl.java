package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportListEntryDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportStatus;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.repository.ReportDao;
import at.ac.tuwien.sepr.groupphase.backend.service.ReportService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReportServiceImpl implements ReportService {
    private final ReportDao dao;

    public ReportServiceImpl(ReportDao dao) {
        this.dao = dao;
    }

    public List<ReportListEntryDto> getAllReports() {
        return dao.getAllReports();
    }

    public void updateReportStatus(ReportUpdateDto dto) {
        dao.updateStatus(dto);
    }

    public int createReport(ReportCreateDto dto) {
        ReportCreateDto toCreate = new ReportCreateDto(
            dto.reportedId(),
            dto.reporterId(),
            dto.reportMessage(),
            ReportStatus.PENDING,
            LocalDateTime.now(),
            dto.violation1(),
            dto.violation2(),
            dto.violation3(),
            dto.violation4()
        );

        //TODO: add Validation
        return dao.create(toCreate);
    }
}
