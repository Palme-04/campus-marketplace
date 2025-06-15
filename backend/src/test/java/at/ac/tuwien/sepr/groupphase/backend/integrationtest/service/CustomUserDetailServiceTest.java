package at.ac.tuwien.sepr.groupphase.backend.integrationtest.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.*;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.UserAlreadyTakenException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.AccountJdbcDao;
import at.ac.tuwien.sepr.groupphase.backend.security.JwtTokenizer;
import at.ac.tuwien.sepr.groupphase.backend.service.UserImageService;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.CustomUserDetailService;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.ImageValidator;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.StripeService;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.UserValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

class CustomUserDetailServiceTest {

    private AccountJdbcDao accountJdbcDao;
    private PasswordEncoder passwordEncoder;
    private ImageValidator imageValidator;
    private UserImageService imageService;
    private UserValidator userValidator;
    private StripeService stripeService;

    private CustomUserDetailService customUserDetailService;

    @BeforeEach
    void setUp() {
        accountJdbcDao = mock(AccountJdbcDao.class);
        passwordEncoder = mock(PasswordEncoder.class);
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
            userId, "oldUsername", "old@email.com", "USER", UserStatus.ACTIVE, "old/path/image.jpg", "1010", "Wien", "Max", "Mustermann", "Altbeschreibung"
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
            userId, "testuser", "user@example.com", "USER", UserStatus.ACTIVE, "old/path.jpg",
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
            userId, "olduser", "old@example.com", "USER", UserStatus.ACTIVE, "old.jpg",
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
            userId, "user123", "user@example.com", "USER", UserStatus.ACTIVE,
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

    @Test
    void login_withValidCredentials_shouldReturnToken() {
        // Arrange
        String email = "user@example.com";
        String password = "secret";
        int userId = 1;

        UserLoginDto loginDto = new UserLoginDto();
        loginDto.setEmail(email);
        loginDto.setPassword(password);

        ApplicationUser user = new ApplicationUser();
        user.setId(userId);
        user.setEmail(email);
        user.setPassword("encodedSecret");
        user.setRole("ROLE_USER");
        user.setStatus(UserStatus.ACTIVE);

        ApplicationUserDetailDto userDto = new ApplicationUserDetailDto(
            userId, "user", email, "ROLE_USER", UserStatus.ACTIVE, null,
            null, null, null, null, null
        );


        when(accountJdbcDao.findByEmail(email)).thenReturn(user);
        when(accountJdbcDao.getByEmail(email)).thenReturn(userDto);
        when(accountJdbcDao.findByUsername(any())).thenReturn(null);
        when(accountJdbcDao.getById(userId)).thenReturn(userDto);
        when(accountJdbcDao.getAll()).thenReturn(List.of(user));

        PasswordEncoder encoder = mock(PasswordEncoder.class);
        JwtTokenizer jwtTokenizer = mock(JwtTokenizer.class);
        ImageValidator validator = mock(ImageValidator.class);
        UserImageService imageService = mock(UserImageService.class);
        UserValidator userValidator = mock(UserValidator.class);
        StripeService stripeService = mock(StripeService.class);

        CustomUserDetailService service = new CustomUserDetailService(
            accountJdbcDao, encoder, jwtTokenizer, validator, imageService, userValidator, stripeService
        );

        when(encoder.matches(password, "encodedSecret")).thenReturn(true);
        when(jwtTokenizer.getAuthToken(eq(email), anyList(), eq(userId))).thenReturn("token123");

        // Act
        String token = service.login(loginDto);

        // Assert
        assertThat(token).isEqualTo("token123");
    }

    @Test
    void login_withInvalidPassword_shouldThrowBadCredentials() {
        // Arrange
        String email = "user@example.com";
        String password = "wrongpass";

        UserLoginDto loginDto = new UserLoginDto();
        loginDto.setEmail(email);
        loginDto.setPassword(password);

        ApplicationUser user = new ApplicationUser();
        user.setId(1);
        user.setEmail(email);
        user.setPassword("correctpass");
        user.setRole("ROLE_USER");

        ApplicationUserDetailDto userDto = new ApplicationUserDetailDto(
            1, "user", email, "ROLE_USER", UserStatus.ACTIVE, null,
            null, null, null, null, null
        );

        when(accountJdbcDao.findByEmail(email)).thenReturn(user);
        when(accountJdbcDao.getByEmail(email)).thenReturn(userDto);

        PasswordEncoder encoder = mock(PasswordEncoder.class);
        when(encoder.matches(password, "correctpass")).thenReturn(false);

        JwtTokenizer jwtTokenizer = mock(JwtTokenizer.class);
        ImageValidator validator = mock(ImageValidator.class);
        UserImageService imageService = mock(UserImageService.class);
        UserValidator userValidator = mock(UserValidator.class);
        StripeService stripeService = mock(StripeService.class);

        CustomUserDetailService service = new CustomUserDetailService(
            accountJdbcDao, encoder, jwtTokenizer, validator, imageService, userValidator, stripeService
        );

        // Act & Assert
        assertThatThrownBy(() -> service.login(loginDto))
            .isInstanceOf(BadCredentialsException.class)
            .hasMessageContaining("Invalid username or password.");
    }

    @Test
    void register_withDuplicateUsername_shouldThrowUserAlreadyTakenException() {
        // Arrange
        ApplicationUserCreateDto dto = new ApplicationUserCreateDto(
            "takenUser", "new@example.com", "password123", "ROLE_USER", UserStatus.ACTIVE
        );

        when(accountJdbcDao.findByUsername("takenUser")).thenReturn(new ApplicationUserDetailDto());

        PasswordEncoder encoder = mock(PasswordEncoder.class);
        JwtTokenizer jwtTokenizer = mock(JwtTokenizer.class);
        ImageValidator validator = mock(ImageValidator.class);
        UserImageService imageService = mock(UserImageService.class);
        UserValidator userValidator = mock(UserValidator.class);
        StripeService stripeService = mock(StripeService.class);

        CustomUserDetailService service = new CustomUserDetailService(
            accountJdbcDao, encoder, jwtTokenizer, validator, imageService, userValidator, stripeService
        );

        // Act & Assert
        assertThatThrownBy(() -> service.register(dto))
            .isInstanceOf(UserAlreadyTakenException.class)
            .hasMessageContaining("Username already in use");
    }

    @Test
    void deleteApplicationUserById_withCorrectPassword_shouldReturnTrue() {
        int userId = 1;
        String email = "test@example.com";
        String rawPassword = "password123";
        String encodedPassword = "$2a$10$encodedPassword";

        ApplicationUserDetailDto userDto = new ApplicationUserDetailDto(
            userId, "testuser", email, "ROLE_USER", UserStatus.ACTIVE, null,
            "1010", "Vienna", "Test", "User", "desc"
        );

        when(accountJdbcDao.getById(userId)).thenReturn(userDto);

        ApplicationUser user = new ApplicationUser();
        user.setEmail(email);
        user.setPassword(encodedPassword);
        user.setRole("ROLE_USER");
        user.setStatus(UserStatus.ACTIVE);

        when(accountJdbcDao.findById(userId)).thenReturn(user);
        when(accountJdbcDao.findByEmail(email)).thenReturn(new ApplicationUser(userId, "testuser", email, encodedPassword, "ROLE_USER", UserStatus.ACTIVE, null, null, "1010", "Vienna", "desc", "Test", "User"));
        when(passwordEncoder.matches(rawPassword, encodedPassword)).thenReturn(true);

        boolean result = customUserDetailService.deleteApplicationUserById(userId, rawPassword);
        assertTrue(result);
        verify(accountJdbcDao).deleteById(userId);
    }

    @Test
    void deleteApplicationUserById_withWrongPassword_shouldReturnFalse() {
        int userId = 1;
        String email = "test@example.com";
        String rawPassword = "wrongPassword";
        String encodedPassword = "$2a$10$encodedPassword";

        ApplicationUserDetailDto user = new ApplicationUserDetailDto(
            userId, "testuser", email, "ROLE_USER", UserStatus.ACTIVE, null,
            "1010", "Vienna", "Test", "User", "desc"
        );

        when(accountJdbcDao.getById(userId)).thenReturn(user);
        when(accountJdbcDao.findByEmail(email)).thenReturn(new ApplicationUser(userId, "testuser", email, encodedPassword, "ROLE_USER", UserStatus.ACTIVE, null, null, "1010", "Vienna", "desc", "Test", "User"));
        when(passwordEncoder.matches(rawPassword, encodedPassword)).thenReturn(false);

        boolean result = customUserDetailService.deleteApplicationUserById(userId, rawPassword);
        assertFalse(result);
        verify(accountJdbcDao, never()).deleteById(anyInt());
    }
    @Test
    void changePassword_withCorrectOldPasswordAndValidNew_shouldReturnTrue() {
        int userId = 1;
        String email = "user@example.com";
        String oldPassword = "oldPass";
        String newPassword = "newPassword123";
        String encodedOldPassword = "$2a$10$encoded";

        ApplicationUserDetailDto userDto = new ApplicationUserDetailDto(
            userId, "user", email, "USER", UserStatus.ACTIVE, null, "1234", "City", "First", "Last", "desc"
        );

        ApplicationUser user = new ApplicationUser();
        user.setEmail(email);
        user.setPassword(encodedOldPassword);
        user.setRole("ROLE_USER");
        user.setStatus(UserStatus.ACTIVE);

        when(accountJdbcDao.getById(userId)).thenReturn(userDto);
        when(accountJdbcDao.findByEmail(email)).thenReturn(user);
        when(passwordEncoder.matches(oldPassword, encodedOldPassword)).thenReturn(true);
        when(passwordEncoder.encode(newPassword)).thenReturn("encodedNew");

        boolean result = customUserDetailService.changePassword(userId, oldPassword, newPassword);

        assertTrue(result);
        verify(accountJdbcDao).resetPassword(userId, "encodedNew");
    }
    @Test
    void changePassword_withWrongOldPassword_shouldReturnFalse() {
        int userId = 1;
        String email = "user@example.com";
        String oldPassword = "wrong";
        String newPassword = "newPassword123";

        ApplicationUserDetailDto userDto = new ApplicationUserDetailDto(
            userId, "user", email, "USER", UserStatus.ACTIVE, null, "1234", "City", "First", "Last", "desc"
        );

        ApplicationUser user = new ApplicationUser();
        user.setEmail(email);
        user.setPassword("correctEncoded");
        user.setRole("ROLE_USER");

        when(accountJdbcDao.getById(userId)).thenReturn(userDto);
        when(accountJdbcDao.findByEmail(email)).thenReturn(user);
        when(passwordEncoder.matches(oldPassword, "correctEncoded")).thenReturn(false);

        boolean result = customUserDetailService.changePassword(userId, oldPassword, newPassword);

        assertFalse(result);
        verify(accountJdbcDao, never()).resetPassword(anyInt(), any());
    }

    @Test
    void changePassword_withShortNewPassword_shouldThrowValidationException() {
        int userId = 1;
        String email = "user@example.com";
        String oldPassword = "oldPass";
        String newPassword = "short";

        ApplicationUserDetailDto userDto = new ApplicationUserDetailDto(
            userId, "user", email, "USER", UserStatus.ACTIVE, null, "1234", "City", "First", "Last", "desc"
        );

        ApplicationUser user = new ApplicationUser();
        user.setEmail(email);
        user.setPassword("encoded");
        user.setRole("ROLE_USER");

        when(accountJdbcDao.getById(userId)).thenReturn(userDto);
        when(accountJdbcDao.findByEmail(email)).thenReturn(user);
        when(passwordEncoder.matches(oldPassword, "encoded")).thenReturn(true);

        assertThatThrownBy(() -> customUserDetailService.changePassword(userId, oldPassword, newPassword))
            .isInstanceOf(ValidationException.class)
            .hasMessageContaining("at least 8 characters");

        verify(accountJdbcDao, never()).resetPassword(anyInt(), any());
    }


    @Test
    void getAllUsers_shouldReturnMappedList() {
        ApplicationUser user = new ApplicationUser();
        user.setId(1);
        user.setUsername("user");
        user.setEmail("user@example.com");

        when(accountJdbcDao.getAll()).thenReturn(List.of(user));

        List<ApplicationUserDetailDto> users = customUserDetailService.getAllUsers();

        assertThat(users).hasSize(1);
        assertThat(users.getFirst().email()).isEqualTo("user@example.com");
    }


    @Test
    void findApplicationUserByEmail_withValidEmail_shouldReturnUser() {
        String email = "user@example.com";
        ApplicationUser user = new ApplicationUser();
        user.setEmail(email);

        when(accountJdbcDao.findByEmail(email)).thenReturn(user);

        ApplicationUser result = customUserDetailService.findApplicationUserByEmail(email);

        assertThat(result).isEqualTo(user);
    }

    @Test
    void findApplicationUserByEmail_withInvalidEmail_shouldThrowNotFoundException() {
        when(accountJdbcDao.findByEmail("invalid@example.com")).thenReturn(null);

        assertThatThrownBy(() -> customUserDetailService.findApplicationUserByEmail("invalid@example.com"))
            .isInstanceOf(NotFoundException.class)
            .hasMessageContaining("Could not find the user");
    }

    @Test
    void register_withValidData_shouldCreateAndReturnUserDetailDto() {
        ApplicationUserCreateDto dto = new ApplicationUserCreateDto("newUser", "new@example.com", "pw123456", "ROLE_USER", UserStatus.ACTIVE);
        ApplicationUser user = new ApplicationUser();
        user.setId(1);
        user.setUsername("newUser");
        user.setEmail("new@example.com");

        when(accountJdbcDao.findByUsername("newUser")).thenReturn(null);
        when(accountJdbcDao.findByEmail("new@example.com"))
            .thenReturn(null)  // check before create
            .thenReturn(user); // check after create

        when(passwordEncoder.encode("pw123456")).thenReturn("hashedPW");
        when(accountJdbcDao.create(any())).thenReturn(1);

        ApplicationUserDetailDto result = customUserDetailService.register(dto);

        assertThat(result).isNotNull();
        assertThat(result.username()).isEqualTo("newUser");
        assertThat(result.email()).isEqualTo("new@example.com");
    }


    @Test
    void deleteApplicationUserById_withNonexistentUser_shouldThrowNotFoundException() {
        int userId = 999;
        when(accountJdbcDao.getById(userId)).thenReturn(null);

        assertThatThrownBy(() -> customUserDetailService.deleteApplicationUserById(userId, "anyPassword"))
            .isInstanceOf(NotFoundException.class)
            .hasMessageContaining("Could not find the user with ID");

        verify(accountJdbcDao, never()).deleteById(anyInt());
    }

    @Test
    void changePassword_withNonexistentUser_shouldThrowNotFoundException() {
        int userId = 999;
        when(accountJdbcDao.getById(userId)).thenReturn(null);

        assertThatThrownBy(() -> customUserDetailService.changePassword(userId, "oldPassword", "newPassword123"))
            .isInstanceOf(NotFoundException.class)
            .hasMessageContaining("Could not find the user with ID");

        verify(accountJdbcDao, never()).resetPassword(anyInt(), any());
    }









}