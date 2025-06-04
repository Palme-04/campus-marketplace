package at.ac.tuwien.sepr.groupphase.backend.repository.impl;

import at.ac.tuwien.sepr.groupphase.backend.entity.PasswordResetToken;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.LocalDateTime;

@Repository
public class PasswordResetJdbcDaoImpl implements at.ac.tuwien.sepr.groupphase.backend.repository.PasswordResetJdbcDao {
    private final JdbcTemplate jdbcTemplate;

    public PasswordResetJdbcDaoImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final RowMapper<PasswordResetToken> TOKEN_MAPPER = (rs, rowNum) ->
        new PasswordResetToken(
            rs.getInt("id"),
            rs.getInt("user_id"),
            rs.getString("token"),
            rs.getBoolean("revoked"),
            rs.getTimestamp("expiry_datetime").toLocalDateTime()
        );

    @Override
    public void createToken(int userId, String token, boolean revoked, LocalDateTime expiry) {
        String sql = """
            INSERT INTO password_reset_token (user_id, token, revoked, expiry_datetime)
            VALUES (?, ?, ?, ?)
            """;
        jdbcTemplate.update(sql, userId, token, revoked, Timestamp.valueOf(expiry));
    }

    @Override
    public PasswordResetToken findByToken(String token) {
        try {
            String sql = "SELECT * FROM password_reset_token WHERE token = ?";
            return jdbcTemplate.queryForObject(sql, TOKEN_MAPPER, token);
        } catch (EmptyResultDataAccessException ex) {
            return null;
        }
    }

    @Override
    public void deleteByToken(String token) {
        String sql = "DELETE FROM password_reset_token WHERE token = ?";
        jdbcTemplate.update(sql, token);
    }

    @Override
    public void revokeByToken(String token) {
        String sql = "UPDATE password_reset_token "
            + "SET revoked = TRUE "
            + "WHERE token = ?";
        jdbcTemplate.update(sql, token);
    }

    @Override
    public void revokeByUserId(int userId) {
        String sql = "UPDATE password_reset_token "
            + "SET revoked = TRUE "
            + "WHERE user_id = ?";
        jdbcTemplate.update(sql, userId);
    }
}
