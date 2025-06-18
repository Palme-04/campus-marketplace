package at.ac.tuwien.sepr.groupphase.backend.integrationtest.repository;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserStatus;
import at.ac.tuwien.sepr.groupphase.backend.repository.impl.AccountJdbcDaoImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles({"test", "datagen"})
@SpringBootTest
@Import(AccountJdbcDaoImpl.class)
@Transactional
class AccountJdbcImplTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private AccountJdbcDaoImpl accountJdbcDao;

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("""
            INSERT INTO app_user (username, email, password, role, status)
            VALUES ('testuser', 'test@email.com', 'hashedpw', 'USER', 'ACTIVE')
        """);
    }


    @Test
    void create_shouldInsertUserAndReturnId() {
        ApplicationUserCreateDto newUser = new ApplicationUserCreateDto(
            "newuser", "new@email.com", "newpw", "USER", UserStatus.ACTIVE
        );

        int id = accountJdbcDao.create(newUser);

        ApplicationUserDetailDto created = accountJdbcDao.getById(id);
        assertThat(created.username()).isEqualTo("newuser");
        assertThat(created.email()).isEqualTo("new@email.com");
        assertThat(created.role()).isEqualTo("USER");
        assertThat(created.status()).isEqualTo(UserStatus.ACTIVE);
    }


    @Test
    void getByEmail_shouldReturnExistingUser() {
        ApplicationUserDetailDto result = accountJdbcDao.getByEmail("test@email.com");

        assertThat(result).isNotNull();
        assertThat(result.username()).isEqualTo("testuser");
        assertThat(result.email()).isEqualTo("test@email.com");
    }

    @Test
    void getById_shouldReturnExistingUser() {
        Integer id = jdbcTemplate.queryForObject(
            "SELECT id FROM app_user WHERE email = ?", Integer.class, "test@email.com"
        );

        ApplicationUserDetailDto result = accountJdbcDao.getById(id);

        assertThat(result.username()).isEqualTo("testuser");
    }

    @Test
    void findByEmail_shouldReturnUser_whenEmailExists() {
        var user = accountJdbcDao.findByEmail("test@email.com");
        assertThat(user).isNotNull();
        assertThat(user.getUsername()).isEqualTo("testuser");
    }

    @Test
    void findByEmail_shouldReturnNull_whenEmailDoesNotExist() {
        var user = accountJdbcDao.findByEmail("nonexistent@email.com");
        assertThat(user).isNull();
    }

    @Test
    void findById_shouldReturnUser_whenIdExists() {
        Integer id = jdbcTemplate.queryForObject("SELECT id FROM app_user WHERE email = ?", Integer.class, "test@email.com");
        var user = accountJdbcDao.findById(id);
        assertThat(user).isNotNull();
        assertThat(user.getEmail()).isEqualTo("test@email.com");
    }

    @Test
    void findById_shouldReturnNull_whenIdDoesNotExist() {
        var user = accountJdbcDao.findById(-9999999);
        assertThat(user).isNull();
    }

    @Test
    void findByUsername_shouldReturnUser_whenUsernameExists() {
        var user = accountJdbcDao.findByUsername("testuser");
        assertThat(user).isNotNull();
        assertThat(user.email()).isEqualTo("test@email.com");
    }

    @Test
    void findByUsername_shouldReturnNull_whenUsernameDoesNotExist() {
        var user = accountJdbcDao.findByUsername("noone");
        assertThat(user).isNull();
    }

    @Test
    void updateById_shouldUpdateAndReturnUser() {
        Integer id = jdbcTemplate.queryForObject("SELECT id FROM app_user WHERE email = ?", Integer.class, "test@email.com");
        var updateDto = new ApplicationUserUpdateDto(
                "updatedUser", "updated@email.com", "img.png", "image/png",
                "1010", "Wien", "desc", "Vor", "Nach"
        );
        var updated = accountJdbcDao.updateById(id, updateDto);

        assertThat(updated).isNotNull();
        assertThat(updated.getUsername()).isEqualTo("updatedUser");
        assertThat(updated.getEmail()).isEqualTo("updated@email.com");
    }

    @Test
    void updateById_shouldReturnNull_whenIdDoesNotExist() {
        var updateDto = new ApplicationUserUpdateDto(
                "dummy", "dummy@email.com", null, null, null, null, null, null, null
        );
        var updated = accountJdbcDao.updateById(-999993, updateDto);
        assertThat(updated).isNull();
    }

    @Test
    void resetPassword_shouldUpdatePassword() {
        Integer id = jdbcTemplate.queryForObject("SELECT id FROM app_user WHERE email = ?", Integer.class, "test@email.com");
        int affected = accountJdbcDao.resetPassword(id, "newpass");
        assertThat(affected).isEqualTo(1);
    }

    @Test
    void getAll_shouldReturnAtLeastOneUser() {
        var users = accountJdbcDao.getAll();
        assertThat(users).isNotEmpty();
    }

    @Test
    void removeImagePath_shouldThrow_whenUserIdDoesNotExist() {
        org.junit.jupiter.api.Assertions.assertThrows(
                at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException.class,
                () -> accountJdbcDao.removeImagePath(-999)
        );
    }

    @Test
    void deleteById_shouldRemoveUserAndAssociatedData() {
        Integer id = jdbcTemplate.queryForObject("SELECT id FROM app_user WHERE email = ?", Integer.class, "test@email.com");

        // Zuerst: Artikel 999 anlegen
        jdbcTemplate.update("""
        INSERT INTO article (id, title, description, price, created_at, status, category, seller_id)
        VALUES (999, 'Dummy Title', 'Dummy Desc', 42.0, CURRENT_TIMESTAMP, 'AVAILABLE', 'AlgebraBooks', ?)
    """, id);

        // Jetzt: Abhängige Tabellen

        // report
        jdbcTemplate.update("""
        INSERT INTO report (reported_id, reporter_id, report_message, status, violationInappropriateContent, violationFraudulentActivity, violationHarassmentSpam, violationProhibitedItems)
        VALUES (?, ?, 'dummy report', 'PENDING', false, false, false, false)
    """, id, id);

        // violations_map
        jdbcTemplate.update("""
        INSERT INTO violations_map (user_id, violation_1, violation_2, violation_3, violation_4)
        VALUES (?, false, false, false, false)
    """, id);

        // article_image
        jdbcTemplate.update("INSERT INTO article_image (article_id, url) VALUES (999, 'dummy.jpg')");

        // wishlist_map mit Artikel 999
        jdbcTemplate.update("INSERT INTO wishlist_map (user_id, article_id) VALUES (?, 999)", id);
        jdbcTemplate.update("INSERT INTO wishlist_map (article_id, user_id) VALUES (999, ?)", id);

        // Jetzt: Delete aufrufen
        accountJdbcDao.deleteById(id);

        // Verifikation
        Integer userCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM app_user WHERE id = ?", Integer.class, id);
        assertThat(userCount).isEqualTo(0);

        Integer articleCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM article WHERE seller_id = ?", Integer.class, id);
        assertThat(articleCount).isEqualTo(0);
    }


}
