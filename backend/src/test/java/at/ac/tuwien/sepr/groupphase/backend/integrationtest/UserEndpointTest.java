package at.ac.tuwien.sepr.groupphase.backend.integrationtest;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.UserEndpoint;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;


public class UserEndpointTest {


    @Mock
    private UserService userService;

    @InjectMocks
    private UserEndpoint userEndpoint;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    private void mockAuthenticatedUser(int id, String email) {
        ApplicationUser mockUser = new ApplicationUser();
        mockUser.setId(id);
        mockUser.setEmail(email);

        Authentication authentication = mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn(mockUser);

        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
    }
    @Tag("UnitTest")
    @Test
    void getCurrentUser_authenticatedUser_shouldReturnUserProfile() {
        // Arrange
        int userId = 1;
        mockAuthenticatedUser(userId, "user@example.com");

        ApplicationUserDetailDto dto = new ApplicationUserDetailDto(userId,  null,"user@example.com", null, null, null, null, null, null, null, null);


        when(userService.findApplicationUserById(userId)).thenReturn(dto);

        // Act
        ResponseEntity<ApplicationUserDetailDto> response = userEndpoint.getCurrentUser();

        // Assert
        assertThat(response.getStatusCodeValue()).isEqualTo(200);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getEmail()).isEqualTo("user@example.com");
    }
    @Tag("UnitTest")
    @Test
    void updateCurrentUser_validInput_shouldReturnUpdatedUserProfile() throws ValidationException, IOException {
        // Arrange
        int userId = 2;
        mockAuthenticatedUser(userId, "update@example.com");

        ApplicationUserUpdateDto updateDto = new ApplicationUserUpdateDto(null,null,null,null,null,null,null,null,null);
        MockMultipartFile image = new MockMultipartFile("image", "test.jpg", "image/jpeg", "dummy".getBytes());

        ApplicationUser updatedUser = new ApplicationUser();
        updatedUser.setId(userId);
        updatedUser.setEmail("updated@example.com");

        when(userService.updateApplicationUserById(eq(userId), eq(updateDto), eq(image)))
            .thenReturn(updatedUser);

        // Act
        ResponseEntity<ApplicationUserDetailDto> response = userEndpoint.updateCurrentUser(updateDto, image);

        // Assert
        assertThat(response.getStatusCodeValue()).isEqualTo(200);
        assertThat(response.getBody().getEmail()).isEqualTo("updated@example.com");
    }
    @Tag("UnitTest")
    @Test
    void updateCurrentUser_invalidInput_shouldThrowValidationException() throws IOException {
        // Arrange
        int userId = 3;
        mockAuthenticatedUser(userId, "invalid@example.com");

        ApplicationUserUpdateDto updateDto = new ApplicationUserUpdateDto(null,null,null,null,null,null,null,null,null);
        MockMultipartFile image = new MockMultipartFile("image", "bad.png", "image/png", "bad".getBytes());

        when(userService.updateApplicationUserById(eq(userId), eq(updateDto), eq(image)))
            .thenThrow(new ValidationException("Invalid input"));

        // Act & Assert
        assertThatThrownBy(() -> userEndpoint.updateCurrentUser(updateDto, image))
            .isInstanceOf(ValidationException.class)
            .hasMessageContaining("Invalid input");
    }
    @Tag("UnitTest")
    @Test
    void getUserById_existingId_shouldReturnUserProfile() {
        // Arrange
        int userId = 4;
        ApplicationUserDetailDto dto = new ApplicationUserDetailDto(userId,  null,"byid@example.com", null, null, null, null, null, null, null, null);


        when(userService.findApplicationUserById(userId)).thenReturn(dto);

        // Act
        ResponseEntity<ApplicationUserDetailDto> response = userEndpoint.getUserById(userId);

        // Assert
        assertThat(response.getStatusCodeValue()).isEqualTo(200);
        assertThat(response.getBody().getEmail()).isEqualTo("byid@example.com");
    }




}
