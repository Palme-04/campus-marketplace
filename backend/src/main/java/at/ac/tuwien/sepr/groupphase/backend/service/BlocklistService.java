package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;

import java.util.List;

public interface BlocklistService {

    void createBlocklistEntry(int userId, int blockId);

    void deleteBlocklistEntry(int userId, int blockId);

    int getBlocklistEntryByIds(int userId, int blockId);

    List<ApplicationUser> getAllBlocklistEntriesByUser(int userId);


}
