package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.entity.ChatMessage;
import at.ac.tuwien.sepr.groupphase.backend.repository.ChatMessageJdbcDao;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.time.LocalDateTime;

@Controller
public class ChatController {

    private final SimpMessagingTemplate template;
    private final ChatMessageJdbcDao dao;

    public ChatController(SimpMessagingTemplate template, ChatMessageJdbcDao dao) {
        this.template = template;
        this.dao = dao;
    }

    @MessageMapping("/chat.send")
    public void sendMessage(ChatMessage msg) {
        if (msg.getTimestamp() == null) {
            msg.setTimestamp(LocalDateTime.now());
        }

        dao.save(msg);

        String topicForSender    = String.format("/topic/chat/%d/%d", msg.getSenderId(),    msg.getArticleId());
        String topicForRecipient = String.format("/topic/chat/%d/%d", msg.getRecipientId(), msg.getArticleId());

        template.convertAndSend(topicForSender, msg);
        template.convertAndSend(topicForRecipient, msg);
    }

}
