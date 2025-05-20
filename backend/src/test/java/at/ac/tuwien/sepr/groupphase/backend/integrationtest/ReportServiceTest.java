package at.ac.tuwien.sepr.groupphase.backend.integrationtest;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleCategory;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleListDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleSearchDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleStatus;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportListEntryDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportStatus;
import at.ac.tuwien.sepr.groupphase.backend.service.ArticleService;
import at.ac.tuwien.sepr.groupphase.backend.service.ReportService;
import org.assertj.core.api.AssertionsForClassTypes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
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
            true,
            false,
            true,
            true
        );
        service.createReport(reportCreateDto);

        List<ReportListEntryDto> allReports = service.getAllReports();
        AssertionsForClassTypes.assertThat(allReports.size()).isEqualTo(1);

        ReportCreateDto invalid = new ReportCreateDto(
            -1,
            -1,
            "String reportMessage",
            null,
            null,
            true,
            false,
            true,
            true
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
