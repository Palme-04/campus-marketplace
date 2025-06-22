package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.ChatEndpoint;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ChatOverviewDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.repository.ChatJdbcDao;
import at.ac.tuwien.sepr.groupphase.backend.repository.ChatMessageJdbcDao;
import at.ac.tuwien.sepr.groupphase.backend.repository.impl.ArticleJdbcDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ChatEndpointTest {

    private ChatJdbcDao chatJdbcDao;
    private ChatMessageJdbcDao chatMessageJdbcDao;
    private ArticleJdbcDao articleJdbcDao;
    private ChatEndpoint chatEndpoint;

    @BeforeEach
    void setUp() {
        chatJdbcDao = mock(ChatJdbcDao.class);
        chatMessageJdbcDao = mock(ChatMessageJdbcDao.class);
        articleJdbcDao = mock(ArticleJdbcDao.class);
        chatEndpoint = new ChatEndpoint(chatJdbcDao, chatMessageJdbcDao, articleJdbcDao);
    }

    @Test
    void getChats_shouldReturnUserChats() {
        ApplicationUser user = new ApplicationUser();
        user.setId(5);
        Principal principal = new UsernamePasswordAuthenticationToken(user, null);

        ChatOverviewDto chat1 = new ChatOverviewDto(
            1L, 10L, "Artikel A", 2L, "benutzer2");

        ChatOverviewDto chat2 = new ChatOverviewDto(
            2L, 20L, "Artikel B", 3L, "benutzer3");

        List<ChatOverviewDto> expectedChats = List.of(chat1, chat2);
        when(chatJdbcDao.findChatsForUser(5L)).thenReturn(expectedChats);

        List<ChatOverviewDto> result = chatEndpoint.getChats(principal);

        assertEquals(2, result.size());
        assertEquals("Artikel A", result.get(0).articleTitle());
        assertEquals(3L, result.get(1).conversationPartnerId());
        assertEquals("benutzer3", result.get(1).conversationPartnerUsername());
    }

    @Test
    void getChats_shouldThrowIfPrincipalInvalid() {
        Principal invalidPrincipal = () -> "anonymous";

        IllegalStateException ex = assertThrows(IllegalStateException.class,
            () -> chatEndpoint.getChats(invalidPrincipal));
        assertEquals("Principal is not expected type", ex.getMessage());
    }

    @Test
    void startChat_shouldCallDao() {
        ApplicationUser user = new ApplicationUser();
        user.setId(9);
        Principal principal = new UsernamePasswordAuthenticationToken(user, null);

        chatEndpoint.startChat(99L, 42L, principal);
        verify(chatMessageJdbcDao).findOrCreateChat(9L, 42L, 99L);
    }

    @Test
    void startChat_shouldThrowIfPrincipalInvalid() {
        Principal invalidPrincipal = () -> "anonymous";

        IllegalStateException ex = assertThrows(IllegalStateException.class,
            () -> chatEndpoint.startChat(1L, 2L, invalidPrincipal));
        assertEquals("Principal is not expected type", ex.getMessage());
    }

    @Test
    void getSellerId_shouldReturnSellerIdIfFound() {
        when(articleJdbcDao.findSellerIdByArticleId(100L)).thenReturn(Optional.of(55L));
        Long result = chatEndpoint.getSellerId(100L);
        assertEquals(55L, result);
    }

    @Test
    void getSellerId_shouldThrowNotFoundIfMissing() {
        when(articleJdbcDao.findSellerIdByArticleId(100L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
            () -> chatEndpoint.getSellerId(100L));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        assertTrue(Objects.requireNonNull(ex.getReason()).contains("Seller not found"));
    }
}
