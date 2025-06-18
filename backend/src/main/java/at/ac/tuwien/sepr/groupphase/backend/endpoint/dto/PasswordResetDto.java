package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PasswordResetDto(
    @NotNull(message = "Token must not be null")
    String token,
    @NotNull(message = "New Password must not be null")
    @Size(min = 8, max = 50, message = "New Password must be at least 8 characters long and not longer than 50")
    String newPassword
) {
}
