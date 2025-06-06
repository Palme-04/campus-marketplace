package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.entity.ChatMessage;
import at.ac.tuwien.sepr.groupphase.backend.repository.ChatMessageJdbcDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.time.LocalDateTime;

@Controller
public class ChatController {
    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private ChatMessageJdbcDao chatMessageJdbcDao;

    @MessageMapping("/chat.send")
    public void processMessage(@Payload ChatMessage msg) {
        msg.setTimestamp(LocalDateTime.now());
        chatMessageJdbcDao.save(msg);
        messagingTemplate.convertAndSend(
            "/topic/chat/" + msg.getRecipientId() + "/" + msg.getArticleId(),
            msg
        );
        System.out.println("Sending message to: /topic/chat/" + msg.getRecipientId() + "/" + msg.getArticleId());
        System.out.println("Content: " + msg.getContent());

    }

}
