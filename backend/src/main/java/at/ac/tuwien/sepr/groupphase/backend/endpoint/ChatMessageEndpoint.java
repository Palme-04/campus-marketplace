package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.entity.ChatMessage;
import at.ac.tuwien.sepr.groupphase.backend.repository.ChatMessageJdbcDao;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/messages")
public class ChatMessageEndpoint {

    private final ChatMessageJdbcDao dao;

    public ChatMessageEndpoint(ChatMessageJdbcDao dao) {
        this.dao = dao;
    }

    @GetMapping
    public List<ChatMessage> getMessages(@RequestParam(name = "user1") Long user1,
                                         @RequestParam(name = "user2") Long user2,
                                         @RequestParam(name = "article") Long article) {
        return dao.findMessages(user1, user2, article);
    }
}

