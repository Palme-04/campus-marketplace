package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;


public record ApplicationUserDetailDto(
        int id,
        String email,
        String role,
        String status
) {}

