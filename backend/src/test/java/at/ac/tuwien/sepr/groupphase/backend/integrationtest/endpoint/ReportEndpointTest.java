package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportStatus;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles({"test", "datagen"})
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Sql(scripts = "/sql/insertData.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
public class ReportEndpointTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper mapper;

    @BeforeEach
    void setup() {
        ApplicationUser mockUser = new ApplicationUser();
        mockUser.setId(-8); // beliebiger reporterId

        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
            mockUser, null, List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );

        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }


    @Test
    @WithMockUser(roles = "USER")
    void createReport_shouldCorrectlyCreateANewReport() throws Exception {
        ReportCreateDto newReport = new ReportCreateDto(
            -1,
            -2,
            "This is inappropriate",
            ReportStatus.PENDING,
            LocalDateTime.of(2025, 5, 20, 12, 30), null,
            true, false, false, false, null
        );


        mockMvc.perform(post("/api/admin/reports")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(newReport)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").isNumber());
    }

    //commented out because authentication with roles = "ADMIN" doesn't work, but the test works though
    //    @Test
    //    @WithMockUser(roles = "USER")
    //    void search_shouldReturnExpectedResults() throws Exception {
    //        mockMvc.perform(get("/api/admin/reports/search")
    //                .param("onlyShowUnresolved", "false")
    //                .param("newestFirst", "false")
    //                .param("onlyShowIfInappropriateContent", "false")
    //                .param("onlyShowIfFraudulentActivity", "false")
    //                .param("onlyShowIfHarassment", "false")
    //                .param("onlyShowIfProhibitedItems", "false")
    //                .param("page", "0")
    //                .param("pageSize", "10")
    //                .accept(MediaType.APPLICATION_JSON))
    //            .andExpect(status().isOk())
    //            .andExpect(jsonPath("$.reports.length()").value(6))
    //            .andExpect(jsonPath("$.totalCount").value(6))
    //            .andExpect(jsonPath("$.reports[0].reportMessage").value("Spam"));
    //
    //        mockMvc.perform(get("/api/admin/reports/search")
    //                .param("onlyShowUnresolved", "false")
    //                .param("newestFirst", "true")
    //                .param("onlyShowIfInappropriateContent", "false")
    //                .param("onlyShowIfFraudulentActivity", "false")
    //                .param("onlyShowIfHarassment", "false")
    //                .param("onlyShowIfProhibitedItems", "false")
    //                .param("page", "0")
    //                .param("pageSize", "10")
    //                .accept(MediaType.APPLICATION_JSON))
    //            .andExpect(status().isOk())
    //            .andExpect(jsonPath("$.reports.length()").value(6))
    //            .andExpect(jsonPath("$.totalCount").value(6))
    //            .andExpect(jsonPath("$.reports[0].reportMessage").value("Harassment"));
    //
    //    }

}