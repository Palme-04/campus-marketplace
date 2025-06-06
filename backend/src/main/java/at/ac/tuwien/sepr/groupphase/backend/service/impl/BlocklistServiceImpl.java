package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.repository.BlocklistDao;
import at.ac.tuwien.sepr.groupphase.backend.service.BlocklistService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BlocklistServiceImpl implements BlocklistService {
    private final BlocklistDao dao;


    public BlocklistServiceImpl(BlocklistDao dao) {
        this.dao = dao;
    }

    @Override
    public void createBlocklistEntry(int userId, int blockId) {
        if (dao.getBlocklistEntryByIds(userId, blockId) > 0) {
            return;
        }
        dao.createBlocklistEntry(userId, blockId);
    }

    @Override
    public void deleteBlocklistEntry(int userId, int blockId) {
        dao.deleteBlocklistEntry(userId, blockId);
    }

    @Override
    public int getBlocklistEntryByIds(int userId, int blockId) {
        return dao.getBlocklistEntryByIds(userId, blockId);
    }

    @Override
    public List<ApplicationUser> getAllBlocklistEntriesByUser(int userId) {
        return dao.getAllBlocklistEntriesByUser(userId);
    }
}
