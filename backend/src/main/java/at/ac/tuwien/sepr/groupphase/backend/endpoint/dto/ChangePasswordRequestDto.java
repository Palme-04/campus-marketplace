package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

public record ChangePasswordRequestDto(
    String oldPassword,
    String newPassword
) {}
