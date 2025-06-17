package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PasswordResetDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PasswordResetRequestDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({"test", "datagen"})
class PasswordResetEndpointTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    private PasswordResetRequestDto requestDto;
    private PasswordResetDto resetDto;

    private int userId;
    private String validToken = "test-token";

    @BeforeEach
    void setUp() {

        jdbcTemplate.update("DELETE FROM password_reset_token");
        jdbcTemplate.update("DELETE FROM report");
        jdbcTemplate.update("DELETE FROM violations_map");
        jdbcTemplate.update("DELETE FROM wishlist_map");
        jdbcTemplate.update("DELETE FROM article_image");
        jdbcTemplate.update("DELETE FROM article");
        jdbcTemplate.update("DELETE FROM blocklist_map");
        jdbcTemplate.update("DELETE FROM chat");
        jdbcTemplate.update("DELETE FROM message");
        jdbcTemplate.update("DELETE FROM payment");
        jdbcTemplate.update("DELETE FROM app_user");


        jdbcTemplate.update("""
        INSERT INTO app_user (id, username, email, password, role, status)
        VALUES (1, 'resetuser', 'test@example.com', 'hashed', 'USER', 'ACTIVE')
    """);

        userId = jdbcTemplate.queryForObject(
            "SELECT id FROM app_user WHERE email = 'test@example.com'", Integer.class
        );

        requestDto = new PasswordResetRequestDto("test@example.com");


        jdbcTemplate.update("""
        INSERT INTO password_reset_token (user_id, token, revoked, expiry_datetime)
        VALUES (?, ?, false, ?)
    """, userId, validToken, LocalDateTime.now().plusHours(1));

        resetDto = new PasswordResetDto(validToken, "newPassword123");
    }


    @Test
    void requestPasswordReset_shouldReturnOk() throws Exception {
        mockMvc.perform(post("/api/v1/authentication/password-reset-request")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDto)))
            .andExpect(status().isOk());
    }

    @Test
    void resetPassword_shouldReturnOk_withValidToken() throws Exception {
        mockMvc.perform(post("/api/v1/authentication/password-reset")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(resetDto)))
            .andExpect(status().isOk());
    }

    @Test
    void resetPassword_shouldReturnBadRequest_whenValidationFails() throws Exception {
        PasswordResetDto invalidDto = new PasswordResetDto(null, "12345678");

        mockMvc.perform(post("/api/v1/authentication/password-reset")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidDto)))
            .andExpect(status().isBadRequest());
    }
}
