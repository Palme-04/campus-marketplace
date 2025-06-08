package at.ac.tuwien.sepr.groupphase.backend.integrationtest.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.UserValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UserValidatorTest {

    private UserValidator validator;

    @BeforeEach
    void setUp() {
        validator = new UserValidator();
    }

    @Test
    void validateForUpdate_withInvalidUsername_shouldThrowValidationException() {
        ApplicationUserUpdateDto user = new ApplicationUserUpdateDto(
            "!!!", "max@example.com", null, null, "1010", "Wien", "Beschreibung", "Max", "Mustermann"
        );

        assertThatThrownBy(() -> validator.validateForUpdate(user))
            .isInstanceOf(ValidationException.class)
            .hasMessageContaining("Username contains invalid characters");
    }

    @Test
    void validateForUpdate_withShortFirstName_shouldThrowValidationException() {
        ApplicationUserUpdateDto user = new ApplicationUserUpdateDto(
            "ValidUser", "max@example.com", null, null, "1010", "Wien", "Beschreibung", "M", "Mustermann"
        );

        assertThatThrownBy(() -> validator.validateForUpdate(user))
            .isInstanceOf(ValidationException.class)
            .hasMessageContaining("Firstname must be at least 2 characters long");
    }

    @Test
    void validateForUpdate_withInvalidZipCode_shouldThrowValidationException() {
        ApplicationUserUpdateDto user = new ApplicationUserUpdateDto(
            "ValidUser", "max@example.com", null, null, "A123", "Wien", "Beschreibung", "Max", "Mustermann"
        );

        assertThatThrownBy(() -> validator.validateForUpdate(user))
            .isInstanceOf(ValidationException.class)
            .hasMessageContaining("ZipCode must be exactly 4 digits");
    }

    @Test
    void validateForUpdate_withTooLongDescription_shouldThrowValidationException() {
        String longDescription = "A".repeat(4096);
        ApplicationUserUpdateDto user = new ApplicationUserUpdateDto(
            "ValidUser", "max@example.com", null, null, "1010", "Wien", longDescription, "Max", "Mustermann"
        );

        assertThatThrownBy(() -> validator.validateForUpdate(user))
            .isInstanceOf(ValidationException.class)
            .hasMessageContaining("Description too long");
    }

    @Test
    void validateForUpdate_withValidData_shouldNotThrow() throws ValidationException {
        ApplicationUserUpdateDto user = new ApplicationUserUpdateDto(
            "ValidUser", "max@example.com", null, null, "1010", "Wien", "Beschreibung", "Max", "Mustermann"
        );

        // Should not throw exception
        validator.validateForUpdate(user);
    }
}
