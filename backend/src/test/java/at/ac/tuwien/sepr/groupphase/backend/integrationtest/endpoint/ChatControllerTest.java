package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.ChatController;
import at.ac.tuwien.sepr.groupphase.backend.entity.ChatMessage;
import at.ac.tuwien.sepr.groupphase.backend.repository.ChatMessageJdbcDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class ChatControllerTest {

    private SimpMessagingTemplate messagingTemplate;
    private ChatMessageJdbcDao dao;
    private ChatController chatController;

    @BeforeEach
    void setUp() {
        messagingTemplate = mock(SimpMessagingTemplate.class);
        dao = mock(ChatMessageJdbcDao.class);
        chatController = new ChatController(messagingTemplate, dao);
    }

    @Test
    void sendMessage_shouldSetTimestampIfMissingAndSendToBothTopics() {
        // given
        ChatMessage msg = new ChatMessage();
        msg.setSenderId(1L);
        msg.setRecipientId(2L);
        msg.setArticleId(3L);
        msg.setContent("Hallo Welt");
        msg.setType("TEXT");
        msg.setOfferAmount(99.99);
        msg.setStripeUrl("https://stripe.com/test");
        msg.setTimestamp(null); // deliberately null

        // when
        chatController.sendMessage(msg);

        // then
        assertNotNull(msg.getTimestamp(), "Timestamp should be set");

        verify(dao).save(msg);

        String expectedSenderTopic = "/topic/chat/1/3";
        String expectedRecipientTopic = "/topic/chat/2/3";

        verify(messagingTemplate).convertAndSend(expectedSenderTopic, msg);
        verify(messagingTemplate).convertAndSend(expectedRecipientTopic, msg);
    }

    @Test
    void sendMessage_shouldNotOverrideExistingTimestamp() {
        // given
        LocalDateTime now = LocalDateTime.of(2024, 1, 1, 12, 0);
        ChatMessage msg = new ChatMessage();
        msg.setSenderId(1L);
        msg.setRecipientId(2L);
        msg.setArticleId(3L);
        msg.setContent("Mit Zeit");
        msg.setTimestamp(now);
        msg.setType("OFFER");
        msg.setOfferAmount(150.0);
        msg.setStripeUrl("https://stripe.com/offer");

        // when
        chatController.sendMessage(msg);

        // then
        assertEquals(now, msg.getTimestamp(), "Timestamp should remain unchanged");

        verify(dao).save(msg);
        verify(messagingTemplate).convertAndSend("/topic/chat/1/3", msg);
        verify(messagingTemplate).convertAndSend("/topic/chat/2/3", msg);
    }
}
