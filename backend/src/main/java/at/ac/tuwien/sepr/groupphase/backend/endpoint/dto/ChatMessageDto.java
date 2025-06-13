package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

public class ChatMessageDto {
    private Long senderId;
    private Long recipientId;
    private Long articleId;
    private String content;
    private String timestamp;
    private ChatMessageType type;
    private Double offerAmount;
    private String stripeUrl;
}
