package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.PasswordResetToken;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.repository.AccountJdbcDao;
import at.ac.tuwien.sepr.groupphase.backend.repository.PasswordResetJdbcDao;
import at.ac.tuwien.sepr.groupphase.backend.service.PasswordResetService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
public class PasswordResetServiceImpl implements PasswordResetService {
    private static final Logger LOGGER = LoggerFactory.getLogger(PasswordResetServiceImpl.class);
    private final AccountJdbcDao accountDao;
    private final PasswordResetJdbcDao tokenDao;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender mailSender;
    private final String frontendBaseUrl; // configurable in application.yml

    @Autowired
    public PasswordResetServiceImpl(AccountJdbcDao accountDao,
                                    PasswordResetJdbcDao resetDao,
                                    PasswordEncoder passwordEncoder,
                                    JavaMailSender mailSender,
                                    @org.springframework.beans.factory.annotation.Value("${app.frontend.url}") String frontendBaseUrl) {
        this.accountDao = accountDao;
        this.tokenDao = resetDao;
        this.passwordEncoder = passwordEncoder;
        this.mailSender = mailSender;
        this.frontendBaseUrl = frontendBaseUrl;
    }

    @Override
    public void generateAndSendToken(String email) {
        ApplicationUser user = accountDao.findByEmail(email);
        if (user == null) {
            LOGGER.warn("Password reset requested for non-existent email: {}", email);
            return;
        }

        tokenDao.revokeByUserId(user.getId());

        String token = UUID.randomUUID().toString();
        LocalDateTime expiry = LocalDateTime.now().plusHours(1);

        tokenDao.createToken(user.getId(), token, false, expiry);

        String resetLink = frontendBaseUrl + "/reset-password?token=" + token;

        LOGGER.info("Passwort-Reset-Token for {}: {} {}", email, token, resetLink);

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("uni-projekt@gmx.at"); //our mail account address
        message.setTo(user.getEmail());
        message.setSubject("TUBazar Reset Your Password");
        message.setText("Hello " + user.getUsername() + ",\n\n"
            + "You (or someone else with your E-Mail address) requested a password reset. "
            + "Click the link below to set a new password (valid until "
            + expiry.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")) + "):\n\n"
            + resetLink + "\n\n"
            + "If you did not request this, ignore this message.\n\n"
            + "Best Regards\nYour TUBazar Support-Team");
        mailSender.send(message);
    }

    @Override
    public void resetPassword(String token, String newPassword) {
        PasswordResetToken tokenEntity = tokenDao.findByToken(token);
        if (tokenEntity == null || tokenEntity.expiryDateTime().isBefore(LocalDateTime.now()) || tokenEntity.revoked()) {
            throw new IllegalArgumentException("Token invalid or expired");
        }

        ApplicationUser user = accountDao.findById(tokenEntity.userId());
        if (user == null) {
            throw new NotFoundException("User for provided Token not found");
        }

        String hashed = passwordEncoder.encode(newPassword);
        int updated = accountDao.resetPassword(user.getId(), hashed);
        if (updated < 1) {
            throw new RuntimeException("Error updating password");
        }

        tokenDao.revokeByToken(token);
    }
}
