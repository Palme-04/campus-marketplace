package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.ChatMessage;

import java.util.List;

public interface ChatMessageJdbcDao {

    void save(ChatMessage message);

    List<ChatMessage> findMessages(Long user1Id, Long user2Id, Long articleId);

    Long findOrCreateChat(Long user1, Long user2, Long articleId);

    List<ChatMessage> findMessagesByChatId(Long chatId);

}
