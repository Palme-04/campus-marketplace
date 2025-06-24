package at.ac.tuwien.sepr.groupphase.backend.integrationtest.repository;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportSearchDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportSearchResultDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportStatus;
import at.ac.tuwien.sepr.groupphase.backend.repository.ReportDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;


@ActiveProfiles({"test", "datagen"})
@SpringBootTest
@Transactional
@Sql(scripts = "/sql/insertData.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
public class ReportJdbcDaoTest {

    @Autowired
    private ReportDao dao;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setupChat() {
        jdbcTemplate.update("INSERT INTO chat (id, user1_id, user2_id, article_id) VALUES (?, ?, ?, ?)",
            -1, -1, -2, -1);
    }
    @Test
    void create_shouldCreateReport() {
        ReportCreateDto reportCreateDto = new ReportCreateDto(
        -1,
        -2,
        "String reportMessage",
        ReportStatus.PENDING,
        LocalDateTime.now(), (long) -1,
        true,
        false,
        true,
            true,
            null
        );

        dao.create(reportCreateDto);

        List<ReportDetailDto> reports = dao.getReportsByReportedId(-1);

        assertThat(reports).hasSizeGreaterThanOrEqualTo(1);
        assertThat(reports.getFirst().reporterId()).isEqualTo(-2);
        assertThat(reports.getFirst().reportMessage()).isEqualTo("String reportMessage");
        assertThat(reports.getFirst().status()).isEqualTo(ReportStatus.PENDING);
        assertThat(reports.getFirst().violations()).containsExactlyInAnyOrder("Inappropriate Content", "Harassment / Spam", "Prohibited Items");
    }

    @Test
    void search_returnsExpectedReports() {
        ReportSearchDto reportSearchDto = new ReportSearchDto(
            false,
            false,
            false,
            false,
            false,
            false,
            0,
            10);
        ReportSearchResultDto results = dao.search(reportSearchDto);
        assertThat(results.getReports()).hasSize(10);
        reportSearchDto = new ReportSearchDto(
            false,
            false,
            false,
            false,
            false,
            false,
            0,
            0);
        results = dao.search(reportSearchDto);
        assertThat(results.getReports()).hasSize(16);
        reportSearchDto = new ReportSearchDto(
            true,
            true,
            true,
            true,
            true,
            true,
            0,
            10);
        results = dao.search(reportSearchDto);
        assertThat(results.getReports()).hasSize(0);
    }

}