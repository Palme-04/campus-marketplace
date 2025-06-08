package at.ac.tuwien.sepr.groupphase.backend.integrationtest.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.PasswordResetToken;
import at.ac.tuwien.sepr.groupphase.backend.repository.impl.PasswordResetJdbcDaoImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles({"test", "datagen"})
@SpringBootTest
@Import(PasswordResetJdbcDaoImpl.class)
@Transactional
public class PasswordResetJdbcDaoImplTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PasswordResetJdbcDaoImpl dao;

    private final int userId = 1;
    private final String token = "token123";

    @BeforeEach
    void setup() {
        // Dummy user für FK in password_reset_token
        jdbcTemplate.execute("""
            INSERT INTO app_user (id, username, email, password, role, status)
            VALUES (1, 'user', 'user@email.com', 'pw', 'USER', 'ACTIVE')
        """);
    }

    @Test
    void createToken_shouldInsertCorrectly() {
        LocalDateTime expiry = LocalDateTime.now().plusDays(1);
        dao.createToken(userId, token, false, expiry);

        PasswordResetToken result = dao.findByToken(token);
        assertThat(result).isNotNull();
        assertThat(result.userId()).isEqualTo(userId);
        assertThat(result.token()).isEqualTo(token);
        assertThat(result.revoked()).isFalse();
        assertThat(result.expiryDateTime()).isEqualToIgnoringNanos(expiry);

    }

    @Test
    void findByToken_shouldReturnNull_ifNotExists() {
        PasswordResetToken result = dao.findByToken("nonexistent");
        assertThat(result).isNull();
    }

    @Test
    void deleteByToken_shouldRemoveToken() {
        LocalDateTime expiry = LocalDateTime.now().plusDays(1);
        dao.createToken(userId, token, false, expiry);
        dao.deleteByToken(token);

        PasswordResetToken result = dao.findByToken(token);
        assertThat(result).isNull();
    }

    @Test
    void revokeByToken_shouldSetRevokedTrue() {
        LocalDateTime expiry = LocalDateTime.now().plusDays(1);
        dao.createToken(userId, token, false, expiry);
        dao.revokeByToken(token);

        PasswordResetToken result = dao.findByToken(token);
        assertThat(result).isNotNull();
        assertThat(result.revoked()).isTrue();
    }

    @Test
    void revokeByUserId_shouldRevokeAllTokensForUser() {
        LocalDateTime expiry = LocalDateTime.now().plusDays(1);
        dao.createToken(userId, "token1", false, expiry);
        dao.createToken(userId, "token2", false, expiry);

        dao.revokeByUserId(userId);

        PasswordResetToken result1 = dao.findByToken("token1");
        PasswordResetToken result2 = dao.findByToken("token2");

        assertThat(result1).isNotNull();
        assertThat(result2).isNotNull();
        assertThat(result1.revoked()).isTrue();
        assertThat(result2.revoked()).isTrue();
    }
}
