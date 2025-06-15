package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import java.time.LocalDateTime;

public record PaymentCreateDto(
    int buyer_id,
    int article_id,
    double amount,
    String method,
    String status,
    LocalDateTime paid_at
) {
}
