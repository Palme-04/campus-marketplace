package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component
public class UserValidator {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());


    public void validateForUpdate(ApplicationUserUpdateDto user) throws ValidationException {
        LOGGER.trace("validateForUpdate({})", user);
        List<String> errors = new ArrayList<>();

        validateName(user.username(), errors, "Username");
        validateName(user.firstName(), errors, "Firstname");
        validateName(user.lastName(), errors, "lastname");
        validateName(user.city(), errors, "city");
        validateDescription(user.description(), errors);
        validateZipCode(user.zipCode(), errors);


        if (!errors.isEmpty()) {
            String errorMessage = String.join("\n", errors);
            throw new ValidationException("Validation of user for update failed: " +  errorMessage);
        }
    }

    /**
     * Validates that the name is non-null, non-empty, and not longer than 255 characters.
     */
    private void validateName(String name, List<String> errors, String nameField) {
        if (Objects.equals(nameField, "Username") && (name == null || name.trim().isEmpty())) {
            errors.add(nameField + " is required.");
        } else if (name != null && !name.trim().isEmpty() && name.length() > 255) {
            errors.add(nameField + " must be at most 255 characters long.");
        } else if (name != null && !name.trim().isEmpty() && name.length() < 2) {
            errors.add(nameField + " must be at least 2 characters long.");
        } else {
            if (Objects.equals(nameField, "Username")) {
                assert name != null;
                if (!name.matches("^[a-zA-ZäöüÄÖÜß\\-\\s]+$")) {
                    errors.add(nameField + " contains invalid characters.");
                }
            }
        }
    }

    /**
     * Validates the description length (if provided).
     * Must not exceed 4095 characters.
     */
    private void validateDescription(String description, List<String> errors) {
        if (description != null && !description.trim().isEmpty() && description.length() > 4095) {
            errors.add("Description too long (max 4095 characters).");
        }
    }


    private void validateZipCode(String zipCode, List<String> errors) {
        if (zipCode != null && !zipCode.trim().isEmpty() && !zipCode.matches("^\\d{4}$")) {
            errors.add("ZipCode must be exactly 4 digits.");
        }
    }
}
