package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

/**
 * This Dto is used to send stripe links to the frontend.
 * The Dto may be extended to support expiration dates and further security measures.
 *
 * @param url the generated stripe url
 */
public record StripeLinkResponseDto(
    String url
) {
}
