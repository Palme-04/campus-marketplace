package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;


public record ApplicationUserDetailDto(
        int id,
        String username,
        String email,
        String role,
        String status
) {}

