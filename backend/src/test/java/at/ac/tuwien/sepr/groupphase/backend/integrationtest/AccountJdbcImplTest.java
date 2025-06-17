package at.ac.tuwien.sepr.groupphase.backend.integrationtest;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.repository.impl.AccountJdbcDaoImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserStatus.ACTIVE;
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
            "newuser", "new@email.com", "newpw", "USER", ACTIVE
        );

        int id = accountJdbcDao.create(newUser);

        ApplicationUserDetailDto created = accountJdbcDao.getById(id);
        assertThat(created.username()).isEqualTo("newuser");
        assertThat(created.email()).isEqualTo("new@email.com");
        assertThat(created.role()).isEqualTo("USER");
        assertThat(created.status().name()).isEqualTo("ACTIVE");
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
}
