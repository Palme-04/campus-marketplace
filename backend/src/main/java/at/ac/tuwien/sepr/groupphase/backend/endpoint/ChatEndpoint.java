package at.ac.tuwien.sepr.groupphase.backend.endpoint;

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
        if (!(principal instanceof UsernamePasswordAuthenticationToken token)) {
            throw new IllegalStateException("Principal is not expected type");
        }
        ApplicationUser user = (ApplicationUser) token.getPrincipal();
        return chatJdbcDao.findChatsForUser((long) user.getId());
    }

    @PostMapping("/start")
    public void startChat(@RequestParam("articleId") Long articleId,
                          @RequestParam("recipientId") Long recipientId,
                          Principal principal) {
        if (!(principal instanceof UsernamePasswordAuthenticationToken token)) {
            throw new IllegalStateException("Principal is not expected type");
        }
        ApplicationUser sender = (ApplicationUser) token.getPrincipal();
        chatMessageJdbcDao.findOrCreateChat((long) sender.getId(), recipientId, articleId);
    }

    @GetMapping("/seller")
    public Long getSellerId(@RequestParam("articleId") Long articleId) {
        return articleJdbcDao.findSellerIdByArticleId(articleId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Seller not found"));
    }
}

