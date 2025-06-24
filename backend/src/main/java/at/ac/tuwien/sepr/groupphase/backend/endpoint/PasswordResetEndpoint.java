package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PasswordResetDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PasswordResetRequestDto;
import at.ac.tuwien.sepr.groupphase.backend.service.PasswordResetService;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.RateLimiterService;
import jakarta.annotation.security.PermitAll;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.MailException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/authentication")
public class PasswordResetEndpoint {

    private static final Logger LOGGER = LoggerFactory.getLogger(PasswordResetEndpoint.class);
    private final PasswordResetService passwordResetService;
    private final RateLimiterService rateLimiter;

    @Autowired
    public PasswordResetEndpoint(PasswordResetService passwordResetService, RateLimiterService rateLimiter) {
        this.passwordResetService = passwordResetService;
        this.rateLimiter = rateLimiter;
    }

    @PostMapping("/password-reset-request")
    @PermitAll
    public ResponseEntity<Void> requestPasswordReset(@Valid @RequestBody PasswordResetRequestDto dto, HttpServletRequest request) {
        LOGGER.info("user: {} sent password reset request", dto.email());
        String clientIp = resolveClientIp(request);
        if (!rateLimiter.tryConsume(clientIp)) {
            LOGGER.warn("Rate limit exceeded for IP {}", clientIp);
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }

        try {
            passwordResetService.generateAndSendToken(dto.email());
        } catch (MailException e) {
            LOGGER.error("Could not send reset E-Mail: {}", e.getMessage());
        }
        return ResponseEntity.ok().build();
    }

    private String resolveClientIp(HttpServletRequest request) {

        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {

            return forwardedFor.split(",")[0].trim();
        }

        String forwarded = request.getHeader("Forwarded");
        if (forwarded != null && forwarded.contains("for=")) {
            return forwarded.split("for=")[1].split("[;]")[0].replace("\"", "").trim();
        }

        return request.getRemoteAddr();
    }


    @PostMapping("/password-reset")
    @PermitAll
    public ResponseEntity<Void> resetPassword(@Valid @RequestBody PasswordResetDto dto) {
        passwordResetService.resetPassword(dto.token(), dto.newPassword());
        return ResponseEntity.ok().build();
    }
}
