package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import java.time.LocalDateTime;

public record PaymentCreateDto(
    int buyerId,
    int articleId,
    double amount,
    String method,
    String status,
    LocalDateTime paidAt
) {
}
