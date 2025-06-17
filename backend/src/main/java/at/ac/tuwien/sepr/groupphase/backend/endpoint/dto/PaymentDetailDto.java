package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import java.time.LocalDateTime;

public record PaymentDetailDto(
    int buyerId,
    int articleId,
    double amount,
    String method,
    String status,
    LocalDateTime paidAt
) {
}
