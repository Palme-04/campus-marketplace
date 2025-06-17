package at.ac.tuwien.sepr.groupphase.backend.integrationtest;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.AccountJdbcDao;
import at.ac.tuwien.sepr.groupphase.backend.security.JwtTokenizer;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.CustomUserDetailService;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.ImageValidator;
import at.ac.tuwien.sepr.groupphase.backend.service.UserImageService;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.StripeService;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.UserValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

import static at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserStatus.ACTIVE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class CustomUserDetailServiceTest {

    private AccountJdbcDao accountJdbcDao;
    private ImageValidator imageValidator;
    private UserImageService imageService;
    private UserValidator userValidator;
    private StripeService stripeService;

    private CustomUserDetailService customUserDetailService;

    @BeforeEach
    void setUp() {
        accountJdbcDao = mock(AccountJdbcDao.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        JwtTokenizer jwtTokenizer = mock(JwtTokenizer.class);
        imageValidator = mock(ImageValidator.class);
        imageService = mock(UserImageService.class);
        userValidator = mock(UserValidator.class);
        stripeService = mock(StripeService.class);

        customUserDetailService = new CustomUserDetailService(
            accountJdbcDao, passwordEncoder, jwtTokenizer, imageValidator, imageService, userValidator, stripeService
        );
    }
    /**
     * Tests that a valid user update with an image successfully returns the updated user entity.
     */
    @Test
    void updateApplicationUserById_validData_shouldUpdateAndReturnUser() throws ValidationException, IOException {
        // Arrange
        int userId = 1;
        ApplicationUserUpdateDto updateDto = new ApplicationUserUpdateDto(
            "newUsername", "new@email.com", null, null, "1234", "Wien", "Beschreibung", "Max", "Mustermann"
        );

        MockMultipartFile mockImage = new MockMultipartFile("image", "bild.jpg", "image/jpeg", new byte[]{1, 2, 3});
        String savedImagePath = "saved/path/image.jpg";

        ApplicationUserDetailDto existingUserDto = new ApplicationUserDetailDto(
            userId, "oldUsername", "old@email.com", "USER", ACTIVE, "old/path/image.jpg", "1010", "Wien", "Max", "Mustermann", "Altbeschreibung"
        );

        ApplicationUser updatedUser = new ApplicationUser();
        updatedUser.setId(userId);
        updatedUser.setEmail("new@email.com");
        updatedUser.setUsername("newUsername");
        updatedUser.setImagePath(savedImagePath);

        when(accountJdbcDao.getByEmail("new@email.com")).thenReturn(existingUserDto);
        when(imageValidator.validate(mockImage)).thenReturn(Collections.emptyList());
        when(imageService.saveImage(mockImage)).thenReturn(savedImagePath);
        when(accountJdbcDao.updateById(eq(userId), any())).thenReturn(updatedUser);

        // Act
        ApplicationUser result = customUserDetailService.updateApplicationUserById(userId, updateDto, mockImage, false);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getUsername()).isEqualTo("newUsername");
        assertThat(result.getEmail()).isEqualTo("new@email.com");
        assertThat(result.getImagePath()).isEqualTo(savedImagePath);

        verify(userValidator).validateForUpdate(updateDto);
        verify(imageValidator).validate(mockImage);
        verify(imageService).saveImage(mockImage);
        verify(accountJdbcDao).updateById(eq(userId), any());
    }

    /**
     * Tests that an invalid image during update triggers a ValidationException and halts processing.
     */
    @Test
    void updateApplicationUserById_withInvalidImage_shouldThrowValidationException() throws IOException {
        // Arrange
        int userId = 1;
        ApplicationUserUpdateDto updateDto = new ApplicationUserUpdateDto(
            "testuser", "user@example.com", null, null,
            "1234", "Vienna", "Testbeschreibung", "Test", "User");

        ApplicationUserDetailDto existingUser = new ApplicationUserDetailDto(
            userId, "testuser", "user@example.com", "USER", ACTIVE, "old/path.jpg",
            "1234", "Vienna", "Test", "User", "Testbeschreibung");

        MockMultipartFile invalidImage = new MockMultipartFile(
            "image", "bad.png", MediaType.IMAGE_PNG_VALUE, new byte[]{1, 2, 3});

        when(accountJdbcDao.getByEmail(updateDto.email())).thenReturn(existingUser);
        when(imageValidator.validate(invalidImage)).thenReturn(List.of("invalid format"));

        // Act & Assert
        assertThatThrownBy(() -> customUserDetailService.updateApplicationUserById(userId, updateDto, invalidImage, false))
            .isInstanceOf(ValidationException.class)
            .hasMessageContaining("Image validation failed");

        verify(imageValidator).validate(invalidImage);
        verify(imageService, never()).saveImage(any());
        verify(accountJdbcDao, never()).updateById(anyInt(), any());
    }
    /**
     * Tests that invalid user data (e.g., wrong format or missing fields) results in a ValidationException.
     */
    @Test
    void updateApplicationUserById_withInvalidUserData_shouldThrowValidationException() throws IOException {
        // Arrange
        int userId = 1;
        ApplicationUserUpdateDto invalidDto = new ApplicationUserUpdateDto(
            "", "invalid-email", null, null,
            "1234", "City", "desc", "First", "Last");

        ApplicationUserDetailDto existingUser = new ApplicationUserDetailDto(
            userId, "olduser", "old@example.com", "USER", ACTIVE, "old.jpg",
            "1234", "City", "First", "Last", "desc");

        when(accountJdbcDao.getByEmail(invalidDto.email())).thenReturn(existingUser);

        doThrow(new ValidationException("Validation failed: Username is required."))
            .when(userValidator).validateForUpdate(invalidDto);

        // Act & Assert
        assertThatThrownBy(() -> customUserDetailService.updateApplicationUserById(userId, invalidDto, null, false))
            .isInstanceOf(ValidationException.class)
            .hasMessageContaining("Username is required");

        verify(userValidator).validateForUpdate(invalidDto);
        verify(imageValidator, never()).validate(any());
        verify(imageService, never()).saveImage(any());
        verify(accountJdbcDao, never()).updateById(anyInt(), any());
    }
    /**
     * Tests that a valid user ID returns the expected {@link ApplicationUserDetailDto}.
     */
    @Test
    void findApplicationUserById_withValidId_shouldReturnUserDetailDto() {
        // Arrange
        int userId = 1;
        ApplicationUserDetailDto expectedUser = new ApplicationUserDetailDto(
            userId, "user123", "user@example.com", "USER", ACTIVE,
            "image.jpg", "1234", "Vienna", "Max", "Mustermann", "test");

        when(accountJdbcDao.getById(userId)).thenReturn(expectedUser);

        // Act
        ApplicationUserDetailDto result = customUserDetailService.findApplicationUserById(userId);

        // Assert
        assertThat(result).isEqualTo(expectedUser);
        verify(accountJdbcDao).getById(userId);
    }

    /**
     * Tests that a nonexistent user ID results in a {@link NotFoundException}.
     */
    @Test
    void findApplicationUserById_withInvalidId_shouldThrowNotFoundException() {
        // Arrange
        int invalidId = 999;
        when(accountJdbcDao.getById(invalidId)).thenReturn(null);

        // Act & Assert
        assertThatThrownBy(() -> customUserDetailService.findApplicationUserById(invalidId))
            .isInstanceOf(NotFoundException.class)
            .hasMessageContaining("Could not find the user with the id " + invalidId);

        verify(accountJdbcDao).getById(invalidId);
    }



}