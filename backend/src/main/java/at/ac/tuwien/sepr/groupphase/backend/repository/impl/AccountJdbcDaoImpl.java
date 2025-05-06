package at.ac.tuwien.sepr.groupphase.backend.repository.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.repository.AccountJdbcDao;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class AccountJdbcDaoImpl implements AccountJdbcDao {

    private final JdbcTemplate jdbcTemplate;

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
        user.setStatus(rs.getString("status"));
        return user;
    };

    private static final RowMapper<ApplicationUserDetailDto> DETAIL_ROW_MAPPER = (rs, rowNum) ->
        new ApplicationUserDetailDto(
            rs.getInt("id"),
            rs.getString("username"),
            rs.getString("email"),
            rs.getString("role"),
            rs.getString("status")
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
    public ApplicationUserDetailDto getById(int id) {
        String sql = "SELECT id, username, email, role, status FROM app_user WHERE id = ?";
        return jdbcTemplate.queryForObject(sql, DETAIL_ROW_MAPPER, id);
    }

    @Override
    public ApplicationUserDetailDto getByEmail(String email) {
        String sql = "SELECT id, username, email, role, status FROM app_user WHERE email = ?";
        return jdbcTemplate.queryForObject(sql, DETAIL_ROW_MAPPER, email);
    }

    @Override
    public ApplicationUserDetailDto findByUsername(String username) {
        try {
            String sql = "SELECT id, username, email, role, status FROM app_user WHERE username = ?";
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
        jdbcTemplate.update(sql, user.username(), user.email(), user.password(), user.role(), user.status());

        // Return generated ID
        return jdbcTemplate.queryForObject("SELECT id FROM app_user WHERE email = ?", Integer.class, user.email());
    }

}
