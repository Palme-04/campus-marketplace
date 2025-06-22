package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserStatus;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AdminUserEndpointTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @TestConfiguration
    static class MockConfig {
        @Bean
        @Primary
        public UserService userService() {
            return Mockito.mock(UserService.class);
        }
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAllUsers_shouldReturnList() throws Exception {
        ApplicationUserDetailDto user1 = new ApplicationUserDetailDto(1, "user1", "u1@mail.com", "USER", UserStatus.ACTIVE, null, "1010", "Wien", "Anna", "Test", "");
        ApplicationUserDetailDto user2 = new ApplicationUserDetailDto(2, "user2", "u2@mail.com", "ADMIN", UserStatus.DISABLED, null, "1020", "Wien", "Ben", "Beispiel", "");
        when(userService.getAllUsers()).thenReturn(List.of(user1, user2));

        mockMvc.perform(get("/api/admin/users")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].username").value("user1"))
            .andExpect(jsonPath("$[1].status").value("DISABLED"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getUserById_shouldReturnUser() throws Exception {
        ApplicationUserDetailDto user = new ApplicationUserDetailDto(1, "user1", "u1@mail.com", "USER", UserStatus.ACTIVE, null, "1010", "Wien", "Anna", "Test", "");
        when(userService.findApplicationUserById(1)).thenReturn(user);

        mockMvc.perform(get("/api/admin/users/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.username").value("user1"))
            .andExpect(jsonPath("$.zipCode").value("1010"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateUserStatus_shouldSucceed() throws Exception {
        mockMvc.perform(patch("/api/admin/users/1/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"DISABLED\"}"))
            .andExpect(status().isNoContent());

        verify(userService).changeUserStatus(1, UserStatus.DISABLED);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteUser_shouldSucceed() throws Exception {
        mockMvc.perform(delete("/api/admin/users/42"))
            .andExpect(status().isNoContent());

        verify(userService).adminDeleteUserbyId(42);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateUserRole_shouldSucceed() throws Exception {
        mockMvc.perform(patch("/api/admin/users/1/role")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"role\":\"ADMIN\"}"))
            .andExpect(status().isNoContent());

        verify(userService).changeUserRole(1, "ADMIN");
    }

    @Test
    @WithMockUser(roles = "USER") // Kein Admin
    void allEndpoints_shouldReturnForbiddenForNonAdmin() throws Exception {
        mockMvc.perform(get("/api/admin/users")).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/admin/users/1")).andExpect(status().isForbidden());
        mockMvc.perform(patch("/api/admin/users/1/status")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"status\":\"ACTIVE\"}")).andExpect(status().isForbidden());
        mockMvc.perform(patch("/api/admin/users/1/role")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"role\":\"USER\"}")).andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/admin/users/1")).andExpect(status().isForbidden());
    }
}
