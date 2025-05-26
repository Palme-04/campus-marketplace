package at.ac.tuwien.sepr.groupphase.backend.integrationtest;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportStatus;
import at.ac.tuwien.sepr.groupphase.backend.repository.ReportDao;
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
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ReportDao dao;


    @Test
    void create_shouldCreateReport() {
        ReportCreateDto reportCreateDto = new ReportCreateDto(
        -1,
        -2,
        "String reportMessage",
        ReportStatus.PENDING,
        LocalDateTime.now(),
        true,
        false,
        true,
            true
        );

        dao.create(reportCreateDto);

        List<ReportDetailDto> reports = dao.getReportsByReportedId(-1);

        assertThat(reports).hasSizeGreaterThanOrEqualTo(1);
        assertThat(reports.get(0).reporterId()).isEqualTo(-2);
        assertThat(reports.get(0).reportMessage()).isEqualTo("String reportMessage");
        assertThat(reports.get(0).status()).isEqualTo(ReportStatus.PENDING);
        assertThat(reports.get(0).violations()).containsExactlyInAnyOrder(1, 3, 4);
    }

}