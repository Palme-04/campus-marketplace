package at.ac.tuwien.sepr.groupphase.backend.repository.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserStatus;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.repository.BlocklistDao;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Repository
public class BlocklistJdbcDao implements BlocklistDao {
    private final JdbcTemplate jdbc;

    public BlocklistJdbcDao(JdbcTemplate jdbcTemplate) {
        this.jdbc = jdbcTemplate;
    }


    @Override
    public void createBlocklistEntry(int userId, int blockId) {
        String sql = """
        INSERT INTO blocklist_map (user_id, block_id)
        VALUES (?, ?)
            """;

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, new String[]{"ID"});
            ps.setInt(1, userId);
            ps.setInt(2, blockId);
            return ps;
        }, keyHolder);
    }

    @Override
    public void deleteBlocklistEntry(int userId, int blockId) {
        String sql = "DELETE FROM blocklist_map WHERE user_id = ? AND block_id = ?";
        int affected = jdbc.update(sql, userId, blockId);
        if (affected < 1) {
            throw new NotFoundException("Failed to delete blocklist entry for user (" + userId + ") and blocked user (" + blockId + "), because there was no entry");
        }
    }

    @Override
    public int getBlocklistEntryByIds(int userId, int blockId) {
        String sql = "SELECT COUNT(*) FROM blocklist_map WHERE user_id = ? AND block_id = ?";
        return jdbc.queryForObject(sql, Integer.class, userId, blockId);
    }

    @Override
    public List<ApplicationUser> getAllBlocklistEntriesByUser(int userId) {
        String sql = """
        SELECT u.*
        FROM app_user u
        JOIN blocklist_map b ON u.id = b.block_id
        WHERE b.user_id = ?
            """;

        return jdbc.query(sql, this::mapRow, userId);
    }

    private ApplicationUser mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new ApplicationUser(
            rs.getInt("id"),
            rs.getString("username"),
            rs.getString("email"),
            rs.getString("password"),
            rs.getString("role"),
            UserStatus.valueOf(rs.getString("status")),
            rs.getString("image_path"),
            rs.getString("image_media_type"),
            rs.getString("zip_code"),
            rs.getString("city"),
            rs.getString("description"),
            rs.getString("firstname"),
            rs.getString("lastname")
        );
    }
}
