package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ChatInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ChatOverviewDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.repository.ChatJdbcDao;
import at.ac.tuwien.sepr.groupphase.backend.repository.ChatMessageJdbcDao;
import at.ac.tuwien.sepr.groupphase.backend.repository.impl.ArticleJdbcDao;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/chats")
public class ChatEndpoint {

    private final ChatJdbcDao chatJdbcDao;
    private final ChatMessageJdbcDao chatMessageJdbcDao;
    private final ArticleJdbcDao articleJdbcDao;

    public ChatEndpoint(ChatJdbcDao chatJdbcDao, ChatMessageJdbcDao chatMessageJdbcDao, ArticleJdbcDao articleJdbcDao) {
        this.chatJdbcDao = chatJdbcDao;
        this.chatMessageJdbcDao = chatMessageJdbcDao;
        this.articleJdbcDao = articleJdbcDao;
    }

    @GetMapping
    public List<ChatOverviewDto> getChats(Principal principal) {
        ApplicationUser user = extractUserFromPrincipal(principal);
        return chatJdbcDao.findChatsForUser((long) user.getId());
    }

    @PostMapping("/start")
    public Long startChat(@RequestParam("articleId") Long articleId,
                          Principal principal) {

        ApplicationUser sender = extractUserFromPrincipal(principal);
        long senderId = sender.getId();

        Long sellerId = articleJdbcDao.findSellerIdByArticleId(articleId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Article not found"));

        if (sellerId.equals(senderId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "You cannot start a chat on your own article");
        }

        return chatMessageJdbcDao.findOrCreateChat(senderId, sellerId, articleId);
    }


    @GetMapping("/seller")
    public Long getSellerId(@RequestParam("articleId") Long articleId) {
        return articleJdbcDao.findSellerIdByArticleId(articleId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Seller not found"));
    }

    private ApplicationUser extractUserFromPrincipal(Principal principal) {
        if (!(principal instanceof UsernamePasswordAuthenticationToken token)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid authentication token");
        }
        Object principalObj = token.getPrincipal();
        if (!(principalObj instanceof ApplicationUser user)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid user details in token");
        }
        return user;
    }

    @GetMapping("/info")
    public ChatInfoDto getChatInfo(@RequestParam("chatId") Long chatId, Principal principal) {
        ApplicationUser requester = extractUserFromPrincipal(principal);

        if (!chatJdbcDao.isParticipantInChat((long) requester.getId(), chatId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not a participant in this chat");
        }

        return chatJdbcDao.findChatInfo(chatId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Chat not found"));
    }

}


