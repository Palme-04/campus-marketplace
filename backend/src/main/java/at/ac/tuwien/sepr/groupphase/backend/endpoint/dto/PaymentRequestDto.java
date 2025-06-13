package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

public record PaymentRequestDto(
    int productId,
    int sellerId,
    String successUrl,
    String failureUrl,
    double negotiatedPrice
) {
}
