package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;

import java.util.List;
import java.util.Map;

public interface BlocklistDao {
    void createBlocklistEntry(int userId, int blockId);

    void deleteBlocklistEntry(int userId, int blockId);

    int getBlocklistEntryByIds(int userId, int blockId);

    List<ApplicationUser> getAllBlocklistEntriesByUser(int userId);
}
