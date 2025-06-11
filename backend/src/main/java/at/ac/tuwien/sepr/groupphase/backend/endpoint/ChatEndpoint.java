package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ChatOverviewDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.repository.ChatJdbcDao;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/chats")
public class ChatEndpoint {

    private final ChatJdbcDao dao;

    public ChatEndpoint(ChatJdbcDao dao) {
        this.dao = dao;
    }

    @GetMapping
    public List<ChatOverviewDto> getChats(Principal principal) {
        if (!(principal instanceof UsernamePasswordAuthenticationToken token)) {
            throw new IllegalStateException("Principal is not expected type");
        }
        ApplicationUser user = (ApplicationUser) token.getPrincipal();
        return dao.findChatsForUser((long) user.getId());
    }

}

