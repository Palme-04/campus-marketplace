package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.UserEndpoint;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ChangePasswordRequestDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.DeleteAccountRequestDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserStatus;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.IOException;
import java.util.Objects;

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

    private AutoCloseable closeable;

    @BeforeEach
    void setup() {
        closeable = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void tearDown() throws Exception {
        closeable.close();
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
    /**
     * Tests that an authenticated user can successfully retrieve their own profile data.
     */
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
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getEmail()).isEqualTo("user@example.com");
    }
    /**
     * Tests that updating the user profile with valid input and image returns the updated user data.
     */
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

        when(userService.updateApplicationUserById(eq(userId), eq(updateDto), eq(image), eq(false)))
            .thenReturn(updatedUser);

        // Act
        ResponseEntity<ApplicationUserDetailDto> response = userEndpoint.updateCurrentUser(updateDto, image, false);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(Objects.requireNonNull(response.getBody()).getEmail()).isEqualTo("updated@example.com");
    }

    /**
     * Tests that updating the user profile with invalid input results in a ValidationException.
     */
    @Tag("UnitTest")
    @Test
    void updateCurrentUser_invalidInput_shouldThrowValidationException() throws IOException {
        // Arrange
        int userId = 3;
        mockAuthenticatedUser(userId, "invalid@example.com");

        ApplicationUserUpdateDto updateDto = new ApplicationUserUpdateDto(null,null,null,null,null,null,null,null,null);
        MockMultipartFile image = new MockMultipartFile("image", "bad.png", "image/png", "bad".getBytes());

        when(userService.updateApplicationUserById(eq(userId), eq(updateDto), eq(image), eq(false)))
            .thenThrow(new ValidationException("Invalid input"));

        // Act & Assert
        assertThatThrownBy(() -> userEndpoint.updateCurrentUser(updateDto, image, false))
            .isInstanceOf(ValidationException.class)
            .hasMessageContaining("Invalid input");
    }

    /**
     * Tests that retrieving a user by an existing ID returns the corresponding user profile data.
     */
    @Tag("UnitTest")
    @Test
    void getUserById_existingId_shouldReturnUserProfile() {
        // Arrange
        int userId = 4;
        ApplicationUserDetailDto dto = new ApplicationUserDetailDto(userId,  null,"byid@example.com", null, UserStatus.ACTIVE, null, null, null, null, null, null);


        when(userService.findApplicationUserById(userId)).thenReturn(dto);

        // Act
        ResponseEntity<ApplicationUserDetailDto> response = userEndpoint.getUserById(userId);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(Objects.requireNonNull(response.getBody()).getEmail()).isEqualTo("byid@example.com");
    }

    /**
     * Tests that deleting the current user with correct password returns no content.
     */
    @Tag("UnitTest")
    @Test
    void deleteCurrentUserAccount_validPassword_shouldReturnNoContent() {
        // Arrange
        int userId = 5;
        mockAuthenticatedUser(userId, "delete@example.com");

        DeleteAccountRequestDto request = new DeleteAccountRequestDto("correct-password");

        when(userService.deleteApplicationUserById(userId, "correct-password")).thenReturn(true);

        // Act
        ResponseEntity<?> response = userEndpoint.deleteCurrentUserAccount(request);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }

    /**
     * Tests that deleting the current user with incorrect password returns unauthorized.
     */
    @Tag("UnitTest")
    @Test
    void deleteCurrentUserAccount_invalidPassword_shouldReturnUnauthorized() {
        // Arrange
        int userId = 6;
        mockAuthenticatedUser(userId, "deletefail@example.com");

        DeleteAccountRequestDto request = new DeleteAccountRequestDto("wrong-password");

        when(userService.deleteApplicationUserById(userId, "wrong-password")).thenReturn(false);

        // Act
        ResponseEntity<?> response = userEndpoint.deleteCurrentUserAccount(request);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(response.getBody()).isEqualTo("Invalid password.");
    }

    /**
     * Tests that changing password with correct current password returns no content.
     */
    @Tag("UnitTest")
    @Test
    void changePassword_validPassword_shouldReturnNoContent() {
        // Arrange
        int userId = 7;
        mockAuthenticatedUser(userId, "changepass@example.com");

        ChangePasswordRequestDto request = new ChangePasswordRequestDto("oldPass", "newSecurePass123");

        when(userService.changePassword(userId, "oldPass", "newSecurePass123")).thenReturn(true);

        // Act
        ResponseEntity<?> response = userEndpoint.changePassword(request);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }

    /**
     * Tests that changing password with incorrect current password returns unauthorized.
     */
    @Tag("UnitTest")
    @Test
    void changePassword_invalidCurrentPassword_shouldReturnUnauthorized() {
        // Arrange
        int userId = 8;
        mockAuthenticatedUser(userId, "changepassfail@example.com");

        ChangePasswordRequestDto request = new ChangePasswordRequestDto("wrongOld", "newPassword");

        when(userService.changePassword(userId, "wrongOld", "newPassword")).thenReturn(false);

        // Act
        ResponseEntity<?> response = userEndpoint.changePassword(request);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(response.getBody()).isEqualTo("Invalid current password.");
    }

    /**
     * Tests that updateCurrentUser works when deleteImage is true and image is null.
     */
    @Tag("UnitTest")
    @Test
    void updateCurrentUser_deleteImageTrue_shouldDeleteImage() throws ValidationException, IOException {
        // Arrange
        int userId = 9;
        mockAuthenticatedUser(userId, "deleteimage@example.com");

        ApplicationUserUpdateDto updateDto = new ApplicationUserUpdateDto(null,null,null,null,null,null,null,null,null);

        ApplicationUser updatedUser = new ApplicationUser();
        updatedUser.setId(userId);
        updatedUser.setEmail("imageDeleted@example.com");

        when(userService.updateApplicationUserById(eq(userId), eq(updateDto), eq(null), eq(true)))
            .thenReturn(updatedUser);

        // Act
        ResponseEntity<ApplicationUserDetailDto> response = userEndpoint.updateCurrentUser(updateDto, null, true);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(Objects.requireNonNull(response.getBody()).getEmail()).isEqualTo("imageDeleted@example.com");
    }



}
