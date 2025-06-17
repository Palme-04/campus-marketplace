package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ApplicationUserCreateDto(
    @NotNull(message = "Username must not be null")
    String username,

    @NotNull(message = "Email must not be null")
    @Email(message = "Email is not in a correct format")
    String email,

    @NotNull(message = "Password must not be null")
    @Size(min = 8, message = "Password must be at least 8 characters long")
    String password,

    String role,

    UserStatus status
) {}


