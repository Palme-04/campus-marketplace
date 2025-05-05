package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

public record ApplicationUserCreateDto(
    String username,
    String email,
    String password,
    String role,
    String status
) {}

