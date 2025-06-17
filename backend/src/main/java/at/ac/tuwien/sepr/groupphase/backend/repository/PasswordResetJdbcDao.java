package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.PasswordResetToken;

import java.time.LocalDateTime;

public interface PasswordResetJdbcDao {
    void createToken(int userId, String token, boolean revoked, LocalDateTime expiry);

    PasswordResetToken findByToken(String token);

    void deleteByToken(String token);

    void revokeByToken(String token);

    void revokeByUserId(int userId);
}
