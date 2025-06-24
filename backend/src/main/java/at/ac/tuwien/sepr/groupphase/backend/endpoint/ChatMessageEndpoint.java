package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.ChatMessage;
import at.ac.tuwien.sepr.groupphase.backend.repository.ChatJdbcDao;
import at.ac.tuwien.sepr.groupphase.backend.repository.ChatMessageJdbcDao;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/messages")
public class ChatMessageEndpoint {

    private final ChatMessageJdbcDao dao;
    private final ChatJdbcDao chatJdbcDao;

    public ChatMessageEndpoint(ChatMessageJdbcDao dao, ChatJdbcDao chatJdbcDao) {
        this.dao = dao;
        this.chatJdbcDao = chatJdbcDao;
    }

    @GetMapping
    public List<ChatMessage> getMessages(@RequestParam(name = "chatId") Long chatId,
                                         Principal principal) {
        ApplicationUser user = extractUserFromPrincipal(principal);
        if (!chatJdbcDao.isParticipantInChat((long) user.getId(), chatId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not a participant in this chat");
        }
        return dao.findMessagesByChatId(chatId);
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

}

