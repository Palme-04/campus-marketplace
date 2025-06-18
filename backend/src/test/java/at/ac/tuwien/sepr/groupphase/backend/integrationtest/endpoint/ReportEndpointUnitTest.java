package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.ReportEndpoint;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.*;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.service.ArticleService;
import at.ac.tuwien.sepr.groupphase.backend.service.ReportService;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

public class ReportEndpointUnitTest {

    private ReportService reportService;
    private UserService userService;
    private ReportEndpoint endpoint;
    private ArticleService articleService;

    @BeforeEach
    void setUp() {
        reportService = mock(ReportService.class);
        userService = mock(UserService.class);
        articleService = mock(ArticleService.class);
        endpoint = new ReportEndpoint(reportService, userService, articleService);
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }


    private void mockAuthenticatedUser(int id) {
        ApplicationUser user = new ApplicationUser();
        user.setId(id);
        user.setStatus(UserStatus.ACTIVE);
        user.setRole("ROLE_USER");

        Authentication auth = mock(Authentication.class);
        when(auth.getPrincipal()).thenReturn(user);

        SecurityContext context = mock(SecurityContext.class);
        when(context.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(context);
    }

    @Test
    void getAllReports_shouldReturnList() {
        var reports = List.of(
            new ReportListEntryDto(1, 2L, ReportStatus.PENDING, List.of("Inappropriate Content", "Harassment / Spam"), List.of(1,2))
        );
        when(reportService.getAllReports()).thenReturn(reports);

        List<ReportListEntryDto> result = endpoint.getAllReports();

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().reportedId()).isEqualTo(1);
    }

    @Test
    void updateStatus_shouldCallServiceAndReturnDto() {
        var dto = new ReportUpdateDto(1, ReportStatus.RESOLVED);

        ResponseEntity<ReportUpdateDto> response = endpoint.updateStatus(dto);

        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).isEqualTo(dto);
        verify(reportService).updateReportStatus(dto);
    }

    @Test
    void updateSingleReportStatus_idsMatch_shouldUpdateAndReturnOk() {
        var dto = new ReportSingleUpdateDto(5, ReportStatus.RESOLVED);

        ResponseEntity<ReportSingleUpdateDto> response = endpoint.updateSingleReportStatus(5, dto);

        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).isEqualTo(dto);
        verify(reportService).updateReportStatusById(dto);
    }

    @Test
    void updateSingleReportStatus_idsMismatch_shouldReturnBadRequest() {
        var dto = new ReportSingleUpdateDto(3, ReportStatus.RESOLVED);

        ResponseEntity<ReportSingleUpdateDto> response = endpoint.updateSingleReportStatus(4, dto);

        assertThat(response.getStatusCode().is4xxClientError()).isTrue();
        verify(reportService, never()).updateReportStatusById(any());
    }

    @Test
    void getReportsForUser_shouldReturnList() {
        var details = List.of(
            new ReportDetailDto(1, 99, "test", ReportStatus.PENDING, LocalDateTime.now(), (long) -1, List.of("Inappropriate Content", "Fraudulent Activity"), null)
        );
        when(reportService.getReportsForUser(99)).thenReturn(details);

        List<ReportDetailDto> result = endpoint.getReportsForUser(99);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().reportMessage()).isEqualTo("test");
        assertThat(result.getFirst().violations()).contains("Inappropriate Content", "Fraudulent Activity");
    }

    @Test
    void createReport_shouldInjectUserIdAndReturnCreatedId() {
        mockAuthenticatedUser(88);
        var input = new ReportCreateDto(
            10, 0, "test report", null, null, (long) -1,
            true, false, true, false, null
        );

        var activeUserDto = new ApplicationUserDetailDto(
            input.reportedId(),
            "foobar", "foo@bar.com", "ROLE_USER", UserStatus.ACTIVE, null,
            "1010", "Vienna", "Max", "Muster", "description"
        );

        when(userService.findApplicationUserById(input.reportedId())).thenReturn(activeUserDto);

        var expected = new ReportCreateDto(
            10, 88, "test report", null, null, (long) -1,
            true, false, true, false, null
        );

        when(reportService.createReport(expected)).thenReturn(1234);

        ResponseEntity<?> response = endpoint.createReport(input);

        assertThat(response.getStatusCodeValue()).isEqualTo(201);
        assertThat(((Map<?, ?>) response.getBody()).get("id")).isEqualTo(1234);
    }
}
