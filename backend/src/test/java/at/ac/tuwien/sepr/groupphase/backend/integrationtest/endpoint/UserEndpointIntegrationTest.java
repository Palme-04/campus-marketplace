package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;


import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class UserEndpointIntegrationTest {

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
    /**
     * Tests that an authenticated user can successfully retrieve their own profile data.
     */
    @Tag("IntegrationTest")
    @Test
    void getCurrentUser_withAuthenticatedUser_shouldReturnUserProfile() throws Exception {
        // Arrange
        ApplicationUser mockUser = new ApplicationUser();
        mockUser.setId(1);
        mockUser.setEmail("user@example.com");

        ApplicationUserDetailDto dto = new ApplicationUserDetailDto(
            1, null,
            "user@example.com", null, null, null, null, null, null, null, null
        );

        when(userService.findApplicationUserById(1)).thenReturn(dto);

        UsernamePasswordAuthenticationToken auth =
            new UsernamePasswordAuthenticationToken(mockUser, null, List.of(new SimpleGrantedAuthority("ROLE_USER")));

        // Act & Assert
        mockMvc.perform(get("/api/userprofile")
                .with(SecurityMockMvcRequestPostProcessors.authentication(auth))
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.email").value("user@example.com"));
    }

    /**
     * Tests that unauthenticated users are forbidden from accessing the profile endpoint.
     */
    @Tag("IntegrationTest")
    @Test
    void getCurrentUser_withoutAuthentication_shouldReturnForbidden() throws Exception {
        mockMvc.perform(get("/api/userprofile")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isForbidden());
    }
    /**
     * Tests that an authenticated user can update their profile data and receive the updated result.
     */
    @Tag("IntegrationTest")
    @Test
    void updateCurrentUser_withValidData_shouldReturnUpdatedUser() throws Exception {
        // Arrange
        ApplicationUser mockUser = new ApplicationUser();
        mockUser.setId(1);
        mockUser.setEmail("user@example.com");

        UsernamePasswordAuthenticationToken auth =
            new UsernamePasswordAuthenticationToken(mockUser, null, List.of(new SimpleGrantedAuthority("ROLE_USER")));

        ApplicationUser updatedEntity = new ApplicationUser();
        updatedEntity.setId(1);
        updatedEntity.setEmail("user@example.com");
        updatedEntity.setUsername("johnny");
        updatedEntity.setFirstName("John");
        updatedEntity.setLastName("Doe");

        when(userService.updateApplicationUserById(eq(1), any(), any(), eq(false))).thenReturn(updatedEntity);

        String json = """
        {
            "username": "johnny",
            "email": "user@example.com",
            "imagePath": null,
            "imageMediaType": null,
            "zipCode": "1234",
            "city": "Wien",
            "description": "Test user",
            "firstName": "John",
            "lastName": "Doe"
        }
        """;

        MockMultipartFile userPart = new MockMultipartFile(
            "user", "user", "application/json", json.getBytes()
        );

        // Act & Assert
        mockMvc.perform(multipart("/api/userprofile")
                .file(userPart)
                .with(SecurityMockMvcRequestPostProcessors.authentication(auth))
                .with(request -> { request.setMethod("PUT"); return request; }))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.email").value("user@example.com"))
            .andExpect(jsonPath("$.firstName").value("John"))
            .andExpect(jsonPath("$.lastName").value("Doe"))
            .andExpect(jsonPath("$.username").value("johnny"));
    }
    /**
     * Tests that unauthenticated users cannot perform an update and receive a 403 Forbidden response.
     */
    @Tag("IntegrationTest")
    @Test
    void updateCurrentUser_withoutAuthentication_shouldReturnForbidden() throws Exception {
        MockMultipartFile userPart = new MockMultipartFile(
            "user", "user", "application/json",
            """
            {
                "firstName": "John",
                "lastName": "Doe"
            }
            """.getBytes()
        );

        mockMvc.perform(multipart("/api/userprofile")
                .file(userPart)
                .with(request -> {
                    request.setMethod("PUT");
                    return request;
                }))
            .andExpect(status().isForbidden());
    }
}
