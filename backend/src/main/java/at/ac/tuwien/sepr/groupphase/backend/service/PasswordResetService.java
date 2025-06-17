package at.ac.tuwien.sepr.groupphase.backend.service;

public interface PasswordResetService {
    void generateAndSendToken(String email);

    void resetPassword(String token, String newPassword);
}
