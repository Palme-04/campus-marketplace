package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserLoginDto;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class LoginEndpointTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper mapper;

    @Autowired
    private UserService userService;

    @TestConfiguration
    static class MockConfig {
        @Bean
        @Primary
        public UserService userService() {
            return mock(UserService.class);
        }
    }

    @Test
    void login_validCredentials_shouldReturnToken() throws Exception {
        UserLoginDto dto = new UserLoginDto();
        dto.setEmail("max@example.com");
        dto.setPassword("pw123456");

        when(userService.login(dto)).thenReturn("mock-jwt-token");

        mockMvc.perform(post("/api/v1/authentication/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(dto)))
            .andExpect(status().isOk())
            .andExpect(content().string("mock-jwt-token"));
    }

    @Test
    void login_invalidCredentials_shouldReturnUnauthorized() throws Exception {
        UserLoginDto dto = new UserLoginDto();
        dto.setEmail("wrong@example.com");
        dto.setPassword("wrongpass");

        when(userService.login(dto)).thenThrow(new BadCredentialsException("invalid credentials"));

        mockMvc.perform(post("/api/v1/authentication/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(dto)))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void login_blankPassword_shouldReturnBadRequest() throws Exception {
        UserLoginDto dto = new UserLoginDto();
        dto.setEmail("max@example.com");
        dto.setPassword(""); // leer, verletzt @Size(min = 8)

        mockMvc.perform(post("/api/v1/authentication/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(dto)))
            .andExpect(status().isBadRequest())
            .andExpect(content().string(containsString("Password must be at least 8 characters long and not longer than 50")));
    }

    @Test
    void login_invalidEmailFormat_shouldReturnBadRequest() throws Exception {
        UserLoginDto dto = new UserLoginDto();
        dto.setEmail("notanemail");
        dto.setPassword("pw123456");

        mockMvc.perform(post("/api/v1/authentication/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(dto)))
            .andExpect(status().isBadRequest())
            .andExpect(content().string(containsString("Email is not in a correct format")));
    }
}
