package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ChatOverviewDto;

import java.util.List;

public interface ChatJdbcDao {
    List<ChatOverviewDto> findChatsForUser(Long userId);
}

