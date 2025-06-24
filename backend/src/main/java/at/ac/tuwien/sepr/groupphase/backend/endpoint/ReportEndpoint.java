package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleCategory;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleSearchDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleSearchResultListDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportListEntryDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportSearchDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportSearchResultDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportSingleUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserStatus;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.ChatMessage;
import at.ac.tuwien.sepr.groupphase.backend.service.ArticleService;
import at.ac.tuwien.sepr.groupphase.backend.service.ReportService;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/reports")
public class ReportEndpoint {

    private final ReportService service;
    private final UserService userService;
    private final ArticleService articleService;

    public ReportEndpoint(ReportService service, UserService userService, ArticleService articleService) {
        this.service = service;
        this.userService = userService;
        this.articleService = articleService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<ReportListEntryDto> getAllReports() {
        return service.getAllReports();
    }

    @PatchMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ReportUpdateDto> updateStatus(
        @RequestBody ReportUpdateDto dto
    ) {
        service.updateReportStatus(dto);
        return ResponseEntity.ok(dto);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ReportSingleUpdateDto> updateSingleReportStatus(
            @PathVariable("id") int id,
            @RequestBody ReportSingleUpdateDto dto
    ) {
        if (dto.id() != id) {
            return ResponseEntity.badRequest().build();
        }
        service.updateReportStatusById(dto);
        return ResponseEntity.ok(dto);
    }

    @PostMapping
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<?> createReport(
        @RequestBody ReportCreateDto dto
    ) {

        if (userService.findApplicationUserById(dto.reportedId()).status() != UserStatus.ACTIVE) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("You cannot report an inactive or banned user.");
        }

        if (dto.articleId() != null && articleService.getArticleById(dto.articleId()) == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Cannot report non-existing or unavailable article.");
        }

        ApplicationUser user = (ApplicationUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        int userId = user.getId();

        ReportCreateDto dto1 = new ReportCreateDto(
            dto.reportedId(),
            userId,
            dto.reportMessage(),
            null,
            null,
            dto.chatId(),
            dto.violationInappropriateContent(),
            dto.violationFraudulentActivity(),
            dto.violationHarassmentSpam(),
            dto.violationProhibitedItems(),
            dto.articleId()
        );

        int id = service.createReport(dto1);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", id));
    }

    @GetMapping("/{reportedId}")
    @PreAuthorize("hasRole('ADMIN')")
    public List<ReportDetailDto> getReportsForUser(
            @PathVariable("reportedId") int reportedId
    ) {
        return service.getReportsForUser(reportedId);
    }

    @GetMapping("/{reportId}/chat-messages")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ChatMessage>> getLastChatMessagesForReport(@PathVariable("reportId") int reportId) {
        List<ChatMessage> messages = service.getLastMessagesForReport(reportId);
        return ResponseEntity.ok(messages);
    }


    @GetMapping("/search")
    @PreAuthorize("hasRole('ADMIN')") // or hasRole('USER')")
    public ReportSearchResultDto searchReports(
        @RequestParam(name = "onlyShowUnresolved", required = true) boolean onlyShowUnresolved,
        @RequestParam(name = "newestFirst", required = true) boolean newestFirst,
        @RequestParam(name = "onlyShowIfInappropriateContent", required = true) boolean onlyShowIfInappropriateContent,
        @RequestParam(name = "onlyShowIfFraudulentActivity", required = true) boolean onlyShowIfFraudulentActivity,
        @RequestParam(name = "onlyShowIfHarassment", required = true) boolean onlyShowIfHarassment,
        @RequestParam(name = "onlyShowIfProhibitedItems", required = true) boolean onlyShowIfProhibitedItems,
        @RequestParam(name = "page", required = true) int page,
        @RequestParam(name = "pageSize", required = true) int pageSize
    ) {
        ReportSearchDto searchDto = new ReportSearchDto(
            onlyShowUnresolved,
            newestFirst,
            onlyShowIfInappropriateContent,
            onlyShowIfFraudulentActivity,
            onlyShowIfHarassment,
            onlyShowIfProhibitedItems,
            page,
            pageSize
        );

        return service.search(searchDto);
    }

}
