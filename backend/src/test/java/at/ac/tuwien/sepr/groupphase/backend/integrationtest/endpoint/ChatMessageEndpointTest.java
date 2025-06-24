package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.ChatMessageEndpoint;
import at.ac.tuwien.sepr.groupphase.backend.repository.ChatJdbcDao;
import at.ac.tuwien.sepr.groupphase.backend.repository.ChatMessageJdbcDao;
import org.junit.jupiter.api.BeforeEach;
import static org.mockito.Mockito.*;

class ChatMessageEndpointTest {

    private ChatMessageJdbcDao chatMessageJdbcDao;
    private ChatJdbcDao chatJdbcDao;
    private ChatMessageEndpoint endpoint;

    @BeforeEach
    void setUp() {
        chatMessageJdbcDao = mock(ChatMessageJdbcDao.class);
        chatJdbcDao = mock(ChatJdbcDao.class);
        endpoint = new ChatMessageEndpoint(chatMessageJdbcDao, chatJdbcDao);
    }
}
