package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ChatInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ChatOverviewDto;

import java.util.List;
import java.util.Optional;

public interface ChatJdbcDao {
    List<ChatOverviewDto> findChatsForUser(Long userId);

    boolean isParticipantInChat(Long userId, Long chatId);

    Optional<ChatInfoDto> findChatInfo(Long chatId);

}

