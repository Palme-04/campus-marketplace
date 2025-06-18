package at.ac.tuwien.sepr.groupphase.backend.integrationtest.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportStatus;
import at.ac.tuwien.sepr.groupphase.backend.service.ReportService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles({"test", "datagen"})
@SpringBootTest
@Transactional
@Sql(scripts = "/sql/insertData.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
public class ReportServiceTest {

    @Autowired
    private ReportService service;


    @Test
    void createReport_shouldCreateReportAndThrowExceptionIfReportRequestIsInvalid() {
        ReportCreateDto reportCreateDto = new ReportCreateDto(
            -1,
            -2,
            "String reportMessage",
            null,
            null,
            (long) -1,
            true,
            false,
            true,
            true,
            null
        );
        service.createReport(reportCreateDto);

        List<ReportDetailDto> reports = service.getReportsForUser(-1);

        assertThat(reports).hasSizeGreaterThanOrEqualTo(1);
        assertThat(reports.getFirst().reporterId()).isEqualTo(-2);
        assertThat(reports.getFirst().reportMessage()).isEqualTo("String reportMessage");
        assertThat(reports.getFirst().status()).isEqualTo(ReportStatus.PENDING);
        assertThat(reports.getFirst().violations()).containsExactlyInAnyOrder("Inappropriate Content", "Harassment / Spam", "Prohibited Items");

        ReportCreateDto invalid = new ReportCreateDto(
            -1,
            -1,
            "String reportMessage",
            null,
            null,
            (long) -1,
            true,
            false,
            true,
            true,
            null
        );
        Exception exception = null;
        try{
            service.createReport(invalid);
        } catch (Exception e) {
            exception = e;
        }
        assertThat(exception.getMessage()).isEqualTo("User somehow managed to report himself");
    }

}
