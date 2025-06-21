package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ApplicationUserCreateDto(
    @NotNull(message = "Username must not be null")
    String username,

    @NotNull(message = "Email must not be null")
    @Email(message = "Email is not in a correct format")
    @Size(max = 99, message = "Email must not exceed 99 characters")
    String email,

    @NotNull(message = "Password must not be null")
    @Size(min = 8, max = 50, message = "Password must be at least 8 characters long and not longer than 50")
    String password,

    String role,

    UserStatus status
) {
    public ApplicationUserCreateDto {
        if (email != null) {
            email = email.toLowerCase();
        }
    }
}


