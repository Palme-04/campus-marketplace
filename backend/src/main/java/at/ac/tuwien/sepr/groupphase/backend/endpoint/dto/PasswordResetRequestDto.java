package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;

public record PasswordResetRequestDto(
    @NotNull(message = "Email must not be null")
    @Email(message = "Email is not in a correct format")
    String email
) {
}
