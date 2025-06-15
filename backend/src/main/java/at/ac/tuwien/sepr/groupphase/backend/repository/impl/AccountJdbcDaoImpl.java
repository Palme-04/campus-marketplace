package at.ac.tuwien.sepr.groupphase.backend.repository.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserStatus;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.repository.AccountJdbcDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.lang.invoke.MethodHandles;
import java.util.List;

@Repository
public class AccountJdbcDaoImpl implements AccountJdbcDao {

    private final JdbcTemplate jdbcTemplate;
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    public AccountJdbcDaoImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final RowMapper<ApplicationUser> USER_ROW_MAPPER = (rs, rowNum) -> {
        ApplicationUser user = new ApplicationUser();
        user.setId(rs.getInt("id"));
        user.setUsername(rs.getString("username"));
        user.setEmail(rs.getString("email"));
        user.setPassword(rs.getString("password"));
        user.setRole(rs.getString("role"));
        user.setStatus(UserStatus.valueOf(rs.getString("status")));
        user.setImagePath(rs.getString("image_path"));
        user.setImageMediaType(rs.getString("image_media_type"));
        user.setZipCode(rs.getString("zip_code"));
        user.setCity(rs.getString("city"));
        user.setDescription(rs.getString("description"));
        user.setFirstname(rs.getString("firstname"));
        user.setLastname(rs.getString("lastname"));
        return user;
    };

    private static final RowMapper<ApplicationUserDetailDto> DETAIL_ROW_MAPPER = (rs, rowNum) ->
        new ApplicationUserDetailDto(
            rs.getInt("id"),
            rs.getString("username"),
            rs.getString("email"),
            rs.getString("role"),
            UserStatus.valueOf(rs.getString("status")),
            rs.getString("image_path"),
            rs.getString("zip_code"),
            rs.getString("city"),
            rs.getString("firstname"),
            rs.getString("lastname"),
            rs.getString("description")
        );

    @Override
    public ApplicationUser findByEmail(String email) {
        try {
            String sql = "SELECT * FROM app_user WHERE email = ?";
            return jdbcTemplate.queryForObject(sql, USER_ROW_MAPPER, email);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    @Override
    public ApplicationUser findById(int id) {
        try {
            String sql = "SELECT * FROM app_user WHERE id = ?";
            return jdbcTemplate.queryForObject(sql, USER_ROW_MAPPER, id);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    @Override
    public ApplicationUserDetailDto getById(int id) {
        String sql = """
            SELECT id, username, email, role, status,
                   image_path, zip_code,
                   city, firstname, lastname, description
            FROM app_user
            WHERE id = ?
            """;
        return jdbcTemplate.queryForObject(sql, DETAIL_ROW_MAPPER, id);
    }

    @Override
    public ApplicationUserDetailDto getByEmail(String email) {
        String sql = """
          SELECT id, username, email, role, status,
                   image_path, zip_code,
                   city, firstname, lastname, description
            FROM app_user
             WHERE email = ?
            """;
        return jdbcTemplate.queryForObject(sql, DETAIL_ROW_MAPPER, email);
    }

    @Override
    public ApplicationUserDetailDto findByUsername(String username) {
        try {
            String sql = """
               SELECT id, username, email, role, status,
                   image_path, zip_code,
                   city, firstname, lastname, description
                    FROM app_user
                    WHERE username = ?
                """;
            return jdbcTemplate.queryForObject(sql, DETAIL_ROW_MAPPER, username);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    @Override
    public int create(ApplicationUserCreateDto user) {
        String sql = """
            INSERT INTO app_user (username, email, password, role, status)
            VALUES (?, ?, ?, ?, ?)
            """;
        jdbcTemplate.update(sql, user.username(), user.email(), user.password(), user.role(), user.status().name());

        // Return generated ID
        return jdbcTemplate.queryForObject("SELECT id FROM app_user WHERE email = ?", Integer.class, user.email());
    }

    @Override
    public ApplicationUser updateById(int id, ApplicationUserUpdateDto userData) {
        String sql = """
                UPDATE app_user SET
                    username = ?,
                    email = ?,
                    image_path = ?,
                    image_media_type = ?,
                    zip_code = ?,
                    city = ?,
                    description = ?,
                    firstname = ?,
                    lastname = ?
                WHERE id = ?
            """;

        int rowsAffected = jdbcTemplate.update(sql,
            userData.username(),
            userData.email(),
            userData.imagePath(),
            userData.imageMediaType(),
            userData.zipCode(),
            userData.city(),
            userData.description(),
            userData.firstName(),
            userData.lastName(),
            id
        );
        LOGGER.info("Updated rows: {}", rowsAffected);
        if (rowsAffected == 0) {
            return null;
        }


        try {
            String selectSql = "SELECT * FROM app_user WHERE id = ?";
            return jdbcTemplate.queryForObject(selectSql, USER_ROW_MAPPER, id);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }


    @Override
    public void removeImagePath(int userId) throws NotFoundException {

        int updated = jdbcTemplate.update("UPDATE app_user SET image_path = NULL, image_media_type = NULL WHERE id = ?", userId);

        if (updated == 0) {
            throw new NotFoundException("No user with ID " + userId + " found to remove image path.");
        }
    }


    @Override
    public void deleteById(int id) {
        LOGGER.info("Deleting user and all associated data for user ID: {}", id);

        //  Delete user-related reports (as reported and as reporter)
        jdbcTemplate.update("DELETE FROM report WHERE reported_id = ? OR reporter_id = ?", id, id);

        //  Delete from violations map
        jdbcTemplate.update("DELETE FROM violations_map WHERE user_id = ?", id);

        // Delete wishlist entries for user (redundant with FK CASCADE but safe)
        jdbcTemplate.update("DELETE FROM wishlist_map WHERE user_id = ?", id);

        //  Get all article IDs of this user
        List<Integer> articleIds = jdbcTemplate.queryForList(
            "SELECT id FROM article WHERE seller_id = ?", Integer.class, id);

        //  Delete dependent data for articles
        for (Integer articleId : articleIds) {
            jdbcTemplate.update("DELETE FROM wishlist_map WHERE article_id = ?", articleId);
            jdbcTemplate.update("DELETE FROM article_image WHERE article_id = ?", articleId);
        }

        //  Delete articles
        jdbcTemplate.update("DELETE FROM article WHERE seller_id = ?", id);

        //  Delete user
        jdbcTemplate.update("DELETE FROM app_user WHERE id = ?", id);
    }

    @Override
    public void updateStripeCustomerIdByUserId(int id, String stripeCustomerId) {
        String sql = """
                UPDATE app_user SET
                    stripe_customer_id = ?
                WHERE id = ?
            """;

        int rowsAffected = jdbcTemplate.update(sql,
            stripeCustomerId,
            id
        );
        LOGGER.info("Updated stripeCustomerId in {} rows", rowsAffected);
        if (rowsAffected == 0) {
            throw new NotFoundException("No rows modified for method updateStripeCustomerIdByUserId for id: " + id);
        }
    }

    @Override
    public String getStripeCustomerIdByUserId(int id) {
        String sql = """
          SELECT stripe_customer_id
            FROM app_user
             WHERE id = ?
            """;
        List<String> result = jdbcTemplate.query(sql, (rs, rowNum) -> rs.getString("stripe_customer_id"), id);
        return result.isEmpty() ? null : result.getFirst();
    }

    @Override
    public void updateStripeAccountIdByUserId(int id, String stripeAccountId) {
        String sql = """
                UPDATE app_user SET
                    stripe_account_id = ?
                WHERE id = ?
            """;

        int rowsAffected = jdbcTemplate.update(sql,
            stripeAccountId,
            id
        );
        LOGGER.info("Updated stripeAccountId in {} rows", rowsAffected);
        if (rowsAffected == 0) {
            throw new NotFoundException("No rows modified for method updateStripeAccountIdByUserId for id: " + id);
        }
    }

    @Override
    public String getStripeAccountIdByUserId(int id) {
        String sql = """
          SELECT stripe_account_id
            FROM app_user
             WHERE id = ?
            """;
        List<String> result = jdbcTemplate.query(sql, (rs, rowNum) -> rs.getString("stripe_account_id"), id);
        return result.isEmpty() ? null : result.getFirst();
    }


    @Override
    public int resetPassword(int userId, String newPassword) {
        String sql = "UPDATE app_user SET password = ? WHERE id = ?";
        return jdbcTemplate.update(sql, newPassword, userId);
    }

    @Override
    public void updateStatus(int userId, UserStatus status) {
        String sql = "UPDATE app_user SET status = ? WHERE id = ?";
        jdbcTemplate.update(sql, status.name(), userId);
    }

    @Override
    public int countActiveAdmins() {
        String sql = """
        SELECT COUNT(*) FROM app_user
        WHERE role = 'ROLE_ADMIN' AND status = 'ACTIVE'
                     """;
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class);
        return count != null ? count : 0;
    }

    @Override
    public void updateRole(int userId, String role) {
        String sql = "UPDATE app_user SET role = ? WHERE id = ?";
        jdbcTemplate.update(sql, role, userId);
    }

    @Override
    public List<ApplicationUser> getAll() {
        String sql = "SELECT * FROM app_user";
        return jdbcTemplate.query(sql, USER_ROW_MAPPER);
    }
}
