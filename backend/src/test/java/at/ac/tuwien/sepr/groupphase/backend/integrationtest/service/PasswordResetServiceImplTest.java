package at.ac.tuwien.sepr.groupphase.backend.integrationtest.service;

import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.PasswordResetToken;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.repository.AccountJdbcDao;
import at.ac.tuwien.sepr.groupphase.backend.repository.PasswordResetJdbcDao;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.PasswordResetServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class PasswordResetServiceImplTest {

    private PasswordResetServiceImpl service;

    private AccountJdbcDao accountDao;
    private PasswordResetJdbcDao tokenDao;
    private PasswordEncoder passwordEncoder;
    private JavaMailSender mailSender;

    @BeforeEach
    void setUp() {
        accountDao = mock(AccountJdbcDao.class);
        tokenDao = mock(PasswordResetJdbcDao.class);
        passwordEncoder = mock(PasswordEncoder.class);
        mailSender = mock(JavaMailSender.class);

        service = new PasswordResetServiceImpl(accountDao, tokenDao, passwordEncoder, mailSender, "http://localhost:4200");
    }

    @Test
    void generateAndSendToken_withExistingUser_sendsMail() {
        ApplicationUser user = new ApplicationUser();
        user.setId(1);
        user.setUsername("max");
        user.setEmail("max@example.com");

        when(accountDao.findByEmail("max@example.com")).thenReturn(user);

        service.generateAndSendToken("max@example.com");

        verify(tokenDao).revokeByUserId(1);
        verify(tokenDao).createToken(eq(1), anyString(), eq(false), any());
        verify(mailSender).send(any(SimpleMailMessage.class));
    }

    @Test
    void generateAndSendToken_withNonExistentUser_doesNothing() {
        when(accountDao.findByEmail("ghost@example.com")).thenReturn(null);

        service.generateAndSendToken("ghost@example.com");

        verifyNoInteractions(mailSender);
        verify(tokenDao, never()).createToken(anyInt(), any(), anyBoolean(), any());
    }

    @Test
    void resetPassword_withValidToken_updatesPasswordAndRevokesToken() {
        PasswordResetToken token = new PasswordResetToken(
            42,
            1,
            "token123",
            false,
            LocalDateTime.now().plusMinutes(30)
        );
        ApplicationUser user = new ApplicationUser();
        user.setId(1);

        when(tokenDao.findByToken("token123")).thenReturn(token);
        when(accountDao.findById(1)).thenReturn(user);
        when(passwordEncoder.encode("newPass123")).thenReturn("hashedPass");
        when(accountDao.resetPassword(1, "hashedPass")).thenReturn(1);

        service.resetPassword("token123", "newPass123");

        verify(tokenDao).revokeByToken("token123");
    }

    @Test
    void resetPassword_withExpiredToken_throwsException() {
        PasswordResetToken token = new PasswordResetToken(
            1,
            1,
            "expired",
            false,
            LocalDateTime.now().minusMinutes(1)
        );
        when(tokenDao.findByToken("expired")).thenReturn(token);

        assertThatThrownBy(() -> service.resetPassword("expired", "irrelevant"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Token invalid or expired");
    }

    @Test
    void resetPassword_withRevokedToken_throwsException() {
        PasswordResetToken token = new PasswordResetToken(
            1,
            1,
            "revoked",
            true,
            LocalDateTime.now().plusMinutes(30)
        );
        when(tokenDao.findByToken("revoked")).thenReturn(token);

        assertThatThrownBy(() -> service.resetPassword("revoked", "irrelevant"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Token invalid or expired");
    }

    @Test
    void resetPassword_userNotFound_throwsNotFoundException() {
        PasswordResetToken token = new PasswordResetToken(
            1,
            99,
            "valid",
            false,
            LocalDateTime.now().plusMinutes(30)
        );
        when(tokenDao.findByToken("valid")).thenReturn(token);
        when(accountDao.findById(99)).thenReturn(null);

        assertThatThrownBy(() -> service.resetPassword("valid", "newPass"))
            .isInstanceOf(NotFoundException.class)
            .hasMessageContaining("User for provided Token not found");
    }

    @Test
    void resetPassword_updateFails_throwsRuntimeException() {
        PasswordResetToken token = new PasswordResetToken(
            1,
            1,
            "valid",
            false,
            LocalDateTime.now().plusMinutes(30)
        );
        ApplicationUser user = new ApplicationUser();
        user.setId(1);

        when(tokenDao.findByToken("valid")).thenReturn(token);
        when(accountDao.findById(1)).thenReturn(user);
        when(passwordEncoder.encode("newPass")).thenReturn("hashed");
        when(accountDao.resetPassword(1, "hashed")).thenReturn(0);

        assertThatThrownBy(() -> service.resetPassword("valid", "newPass"))
            .isInstanceOf(RuntimeException.class)
            .hasMessageContaining("Error updating password");
    }
}
