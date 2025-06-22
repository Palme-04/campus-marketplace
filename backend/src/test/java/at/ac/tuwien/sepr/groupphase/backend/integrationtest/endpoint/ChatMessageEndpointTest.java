package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.ChatMessageEndpoint;
import at.ac.tuwien.sepr.groupphase.backend.entity.ChatMessage;
import at.ac.tuwien.sepr.groupphase.backend.repository.ChatMessageJdbcDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class ChatMessageEndpointTest {

    private ChatMessageJdbcDao dao;
    private ChatMessageEndpoint endpoint;

    @BeforeEach
    void setUp() {
        dao = mock(ChatMessageJdbcDao.class);
        endpoint = new ChatMessageEndpoint(dao);
    }

    @Test
    void getMessages_shouldReturnMessagesFromDao() {
        ChatMessage msg1 = new ChatMessage();
        msg1.setId(1L);
        msg1.setSenderId(1L);
        msg1.setRecipientId(2L);
        msg1.setArticleId(100L);
        msg1.setContent("Hallo");
        msg1.setTimestamp(LocalDateTime.of(2024, 1, 1, 12, 0));

        ChatMessage msg2 = new ChatMessage();
        msg2.setId(2L);
        msg2.setSenderId(2L);
        msg2.setRecipientId(1L);
        msg2.setArticleId(100L);
        msg2.setContent("Antwort");
        msg2.setTimestamp(LocalDateTime.of(2024, 1, 1, 12, 1));

        when(dao.findMessages(1L, 2L, 100L)).thenReturn(List.of(msg1, msg2));

        List<ChatMessage> result = endpoint.getMessages(1L, 2L, 100L);

        assertEquals(2, result.size());
        assertEquals("Hallo", result.get(0).getContent());
        assertEquals("Antwort", result.get(1).getContent());
        verify(dao).findMessages(1L, 2L, 100L);
    }
}
