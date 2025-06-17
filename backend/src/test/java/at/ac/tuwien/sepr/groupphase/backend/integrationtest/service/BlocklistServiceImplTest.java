package at.ac.tuwien.sepr.groupphase.backend.integrationtest.service;

import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.repository.BlocklistDao;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.BlocklistServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class BlocklistServiceImplTest {

    private BlocklistDao dao;
    private BlocklistServiceImpl service;

    @BeforeEach
    void setUp() {
        dao = mock(BlocklistDao.class);
        service = new BlocklistServiceImpl(dao);
    }

    @Test
    void createBlocklistEntry_whenNotExists_shouldCreateEntry() {
        when(dao.getBlocklistEntryByIds(1, 2)).thenReturn(0);

        service.createBlocklistEntry(1, 2);

        verify(dao).getBlocklistEntryByIds(1, 2);
        verify(dao).createBlocklistEntry(1, 2);
    }

    @Test
    void createBlocklistEntry_whenAlreadyExists_shouldNotCreateEntry() {
        when(dao.getBlocklistEntryByIds(1, 2)).thenReturn(1);

        service.createBlocklistEntry(1, 2);

        verify(dao).getBlocklistEntryByIds(1, 2);
        verify(dao, never()).createBlocklistEntry(anyInt(), anyInt());
    }

    @Test
    void deleteBlocklistEntry_shouldDelegateToDao() {
        service.deleteBlocklistEntry(3, 4);
        verify(dao).deleteBlocklistEntry(3, 4);
    }

    @Test
    void getBlocklistEntryByIds_shouldReturnValueFromDao() {
        when(dao.getBlocklistEntryByIds(5, 6)).thenReturn(42);

        int result = service.getBlocklistEntryByIds(5, 6);

        assertThat(result).isEqualTo(42);
        verify(dao).getBlocklistEntryByIds(5, 6);
    }

    @Test
    void getAllBlocklistEntriesByUser_shouldReturnListFromDao() {
        List<ApplicationUser> users = List.of(new ApplicationUser(), new ApplicationUser());
        when(dao.getAllBlocklistEntriesByUser(7)).thenReturn(users);

        List<ApplicationUser> result = service.getAllBlocklistEntriesByUser(7);

        assertThat(result).hasSize(2);
        verify(dao).getAllBlocklistEntriesByUser(7);
    }
}
