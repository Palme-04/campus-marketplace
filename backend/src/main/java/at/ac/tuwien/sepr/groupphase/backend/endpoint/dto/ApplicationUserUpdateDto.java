package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;

public record ApplicationUserUpdateDto(
    @NotNull(message = "Username must not be null")
    String username,

    @NotNull(message = "Email must not be null")
    @Email(message = "Email is not in a correct format")
    String email,
    String imagePath,
    String imageMediaType,
    String zipCode,
    String city,
    String description,
    String firstName,
    String lastName
) {

}
