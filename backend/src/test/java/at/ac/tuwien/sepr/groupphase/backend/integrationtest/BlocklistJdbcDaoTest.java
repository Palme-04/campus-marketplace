package at.ac.tuwien.sepr.groupphase.backend.integrationtest;

import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.repository.impl.BlocklistJdbcDao;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;


@ActiveProfiles({"test", "datagen"})
@SpringBootTest
@Transactional
@Sql(scripts = "/sql/insertData.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
public class BlocklistJdbcDaoTest {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private BlocklistJdbcDao dao;


    @Test
    void createAndDelete_shouldCreateAndDeleteBlocklistEntries() {
        assertThat(dao.getBlocklistEntryByIds(-1, -2)).isEqualTo(0);

        dao.createBlocklistEntry(-1,-2);
        assertThat(dao.getBlocklistEntryByIds(-1, -2)).isEqualTo(1);

        dao.createBlocklistEntry(-1,-2);
        assertThat(dao.getBlocklistEntryByIds(-1, -2)).isEqualTo(2);

        dao.createBlocklistEntry(-1,-3);
        List<ApplicationUser> blockedUsers = dao.getAllBlocklistEntriesByUser(-1);
        assertThat(blockedUsers.size()).isEqualTo(3);

        dao.deleteBlocklistEntry(-1,-2);
        assertThat(dao.getBlocklistEntryByIds(-1, -2)).isEqualTo(0);
    }

}