package at.ac.tuwien.sepr.groupphase.backend.integrationtest.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.ChatMessage;
import at.ac.tuwien.sepr.groupphase.backend.repository.ChatMessageJdbcDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles({"test", "datagen"})
@SpringBootTest
@Transactional
@Sql(scripts = "/sql/insertData.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
public class ChatMessageJdbcDaoImplTest {

    @Autowired
    private ChatMessageJdbcDao chatMessageJdbcDao;

    private ChatMessage testMessage;

    @BeforeEach
    void setUp() {
        testMessage = new ChatMessage();
        testMessage.setSenderId(-10L);
        testMessage.setRecipientId(-11L);
        testMessage.setArticleId(-100L);
        testMessage.setContent("Testnachricht");
        testMessage.setTimestamp(LocalDateTime.of(2025, 6, 23, 12, 0));
        testMessage.setType("TEXT");
        testMessage.setOfferAmount(null);
        testMessage.setStripeUrl(null);
    }

    @Test
    void save_shouldInsertChatMessageAndCreateChatIfNeeded() {
        chatMessageJdbcDao.save(testMessage);

        List<ChatMessage> messages = chatMessageJdbcDao.findMessages(-10L, -11L, -100L);
        assertThat(messages).isNotEmpty();

        ChatMessage saved = messages.get(0);
        assertThat(saved.getContent()).isEqualTo("Testnachricht");
        assertThat(saved.getSenderId()).isEqualTo(-10L);
        assertThat(saved.getRecipientId()).isEqualTo(-11L);
        assertThat(saved.getArticleId()).isEqualTo(-100L);
        assertThat(saved.getType()).isEqualTo("TEXT");
    }

    @Test
    void findMessages_shouldReturnEmptyListIfNoChatExists() {
        List<ChatMessage> messages = chatMessageJdbcDao.findMessages(-99L, -98L, -888L);
        assertThat(messages).isEmpty();
    }
}
