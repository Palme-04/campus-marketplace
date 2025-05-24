package at.ac.tuwien.sepr.groupphase.backend.repository.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleCategory;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleStatus;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.Article;
import at.ac.tuwien.sepr.groupphase.backend.repository.BlocklistDao;
import org.springframework.jdbc.core.JdbcTemplate;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class BlocklistJdbcDao implements BlocklistDao {
    private final JdbcTemplate jdbcTemplate;

    public BlocklistJdbcDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }


    @Override
    public void createBlocklistEntry(int userId, int blockId) {

    }

    @Override
    public void deleteBlocklistEntry(int userId, int blockId) {

    }

    @Override
    public List<ApplicationUser> getAllBlocklistEntriesByUser(int userId) {
        String sql = """
        SELECT u.*
        FROM app_user u
        JOIN blocklist_map b ON u.id = b.block_id
        WHERE b.user_id = ?
            """;

        return jdbcTemplate.query(sql, this::mapRow, userId);
    }

    private ApplicationUser mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new ApplicationUser(
            rs.getInt("id"),
            rs.getString("username"),
            rs.getString("email"),
            rs.getString("password"),
            rs.getString("role"),
            rs.getString("status"),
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
