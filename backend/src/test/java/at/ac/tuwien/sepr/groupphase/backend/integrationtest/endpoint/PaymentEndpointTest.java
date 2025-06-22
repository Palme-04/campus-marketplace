package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.PaymentEndpoint;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PaymentRequestDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.StripeAccountCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.StripeLinkResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.StripeService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Map;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PaymentEndpointTest {

    private UserService userService;
    private StripeService stripeService;
    private PaymentEndpoint endpoint;

    private HttpServletRequest request;
    private HttpServletResponse response;
    private ApplicationUser mockUser;

    @BeforeEach
    void setUp() {
        userService = mock(UserService.class);
        stripeService = mock(StripeService.class);
        endpoint = new PaymentEndpoint(userService, stripeService);

        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);

        when(request.getScheme()).thenReturn("http");
        when(request.getServerName()).thenReturn("localhost");
        when(request.getServerPort()).thenReturn(8080);

        mockUser = new ApplicationUser();
        mockUser.setId(123);
        mockUser.setEmail("user@example.com");

        Authentication auth = mock(Authentication.class);
        when(auth.getPrincipal()).thenReturn(mockUser);

        SecurityContext context = mock(SecurityContext.class);
        when(context.getAuthentication()).thenReturn(auth);

        SecurityContextHolder.setContext(context);
    }

    @Test
    void refreshAccountOnboardingLink_shouldReturnResponse() throws Exception {
        StripeAccountCreateDto dto = new StripeAccountCreateDto("AT", "http://return", "http://refresh");
        StripeLinkResponseDto expected = new StripeLinkResponseDto("https://stripe.test/setup");
        when(stripeService.generateStripeSetupLink(123, dto)).thenReturn(expected);

        ResponseEntity<StripeLinkResponseDto> responseEntity =
            endpoint.refreshAccountOnboardingLink(request, response, dto);

        assertEquals(expected.url(), Objects.requireNonNull(responseEntity.getBody()).url());
    }

    @Test
    void createStripeAccountOnboardingLink_shouldReturnResponse() throws Exception {
        StripeAccountCreateDto dto = new StripeAccountCreateDto("AT", "http://return", "http://refresh");
        StripeLinkResponseDto expected = new StripeLinkResponseDto("https://stripe.test/setup");
        when(stripeService.generateStripeSetupLink(123, dto)).thenReturn(expected);

        ResponseEntity<StripeLinkResponseDto> responseEntity =
            endpoint.createStripeAccountOnboardingLink(request, response, dto);

        assertEquals(expected.url(), responseEntity.getBody().url());
    }

    @Test
    void createStripeCheckoutSession_shouldReturnResponse() throws Exception {
        PaymentRequestDto paymentRequest = new PaymentRequestDto(
            100, 123, "http://success", "http://fail", 59.99);
        Map<String, String> expected = Map.of("sessionId", "cs_test_abc123");
        when(stripeService.generateStripeCheckoutSession(123, paymentRequest)).thenReturn(expected);

        ResponseEntity<Map<String, String>> responseEntity =
            endpoint.createStripeCheckoutSession(request, response, paymentRequest);

        assertEquals("cs_test_abc123", Objects.requireNonNull(responseEntity.getBody()).get("sessionId"));
    }

    @Test
    void isStripeAccountOnboardingOfCurrentUserComplete_shouldReturnTrue() {
        when(stripeService.stripeAccountOnboardingComplete(123)).thenReturn(true);

        ResponseEntity<Boolean> result = endpoint.isStripeAccountOnboardingOfCurrentUserComplete();

        assertEquals(Boolean.TRUE, result.getBody());
    }

    @Test
    void isStripeAccountOnboardingOfUserById_shouldReturnFalse() {
        when(stripeService.stripeAccountOnboardingComplete(999)).thenReturn(false);

        ResponseEntity<Boolean> result = endpoint.isStripeAccountOnboardingOfUserById(999);

        assertNotEquals(Boolean.TRUE, result.getBody());
    }
}
