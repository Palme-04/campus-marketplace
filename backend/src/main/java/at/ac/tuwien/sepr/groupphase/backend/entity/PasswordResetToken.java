package at.ac.tuwien.sepr.groupphase.backend.entity;

import java.time.LocalDateTime;

public record PasswordResetToken(
    int id,
    int userId,
    String token,
    boolean revoked,
    LocalDateTime expiryDateTime
) {
}
