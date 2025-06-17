package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

public record StripeAccountCreateDto(
    String countryCode,
    String returnUrl,
    String refreshUrl
) {
}
