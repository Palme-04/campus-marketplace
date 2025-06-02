package at.ac.tuwien.sepr.groupphase.backend.integrationtest;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles({"test", "datagen"})
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Sql(scripts = "/sql/insertData.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
public class BlocklistEndpointTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper mapper;

    // // commented out test due to changed implementation of BlocklistEndpoint
    //    @Test
    //    @WithMockUser(roles = "USER", username = "test2@example.com")
    //    void createAndDelete_shouldCorrectlyCreateAndDeleteNewBlocklistEntries() throws Exception {
    //
    //        mockMvc.perform(post("/api/blocklist/{blockId}", -2)
    //                .contentType(MediaType.APPLICATION_JSON))
    //            .andExpect(status().isCreated());
    //
    //        mockMvc.perform(post("/api/blocklist/{blockId}", -3)
    //                .contentType(MediaType.APPLICATION_JSON))
    //            .andExpect(status().isCreated());
    //
    //        mockMvc.perform(get("/api/blocklist"))
    //            .andExpect(status().isOk())
    //            .andExpect(jsonPath("$.length()").value(2));
    //
    //        mockMvc.perform(delete("/api/blocklist/{blockId}", -3)
    //                .contentType(MediaType.APPLICATION_JSON))
    //            .andExpect(status().isNoContent());
    //
    //        mockMvc.perform(get("/api/blocklist", -3))
    //            .andExpect(status().isOk())
    //            .andExpect(jsonPath("$.length()").value(1));
    //
    //    }
}
