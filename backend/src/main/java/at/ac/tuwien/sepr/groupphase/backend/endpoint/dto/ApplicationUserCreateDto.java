package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

public record ApplicationUserCreateDto(
    String email,
    String password,
    String role,
    String status
) {}

