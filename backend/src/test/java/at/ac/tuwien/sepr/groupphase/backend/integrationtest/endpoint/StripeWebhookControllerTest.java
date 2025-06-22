package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.StripeWebhookController;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PaymentCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.service.ArticleService;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.StripeService;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.EventDataObjectDeserializer;
import com.stripe.model.PaymentIntent;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;

import java.io.IOException;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class StripeWebhookControllerTest {

    private StripeWebhookController controller;
    private StripeService stripeService;
    private ArticleService articleService;

    @BeforeEach
    void setUp() throws Exception {
        stripeService = mock(StripeService.class);
        articleService = mock(ArticleService.class);
        controller = new StripeWebhookController(stripeService, articleService);

        var field = StripeWebhookController.class.getDeclaredField("stripeWebhookSecret");
        field.setAccessible(true);
        field.set(controller, "test_secret");
    }

    @Test
    void handleStripeWebhook_shouldReturn200_onUnhandledEvent() throws Exception {
        String payload = "{\"type\":\"random.event\"}";
        String sig = "sig";

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setContent(payload.getBytes());
        request.addHeader("Stripe-Signature", sig);

        Event event = mock(Event.class);
        when(event.getType()).thenReturn("random.event");

        try (MockedStatic<Webhook> mock = mockStatic(Webhook.class)) {
            mock.when(() -> Webhook.constructEvent(payload, sig, "test_secret"))
                .thenReturn(event);

            ResponseEntity<String> response = controller.handleStripeWebhook(request);
            assertEquals(200, response.getStatusCodeValue());
            assertEquals("received", response.getBody());
        }
    }

    @Test
    void handleStripeWebhook_shouldReturn400_onInvalidSignature() throws Exception {
        String payload = "{}";
        String sig = "invalid-sig";

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setContent(payload.getBytes());
        request.addHeader("Stripe-Signature", sig);

        try (MockedStatic<Webhook> mock = mockStatic(Webhook.class)) {
            mock.when(() -> Webhook.constructEvent(payload, sig, "test_secret"))
                .thenThrow(SignatureVerificationException.class);

            ResponseEntity<String> response = controller.handleStripeWebhook(request);
            assertEquals(400, response.getStatusCodeValue());
            assertEquals("Invalid signature", response.getBody());
        }
    }

    @Test
    void handleStripeWebhook_shouldReturn400_onMissingSession() throws Exception {
        String payload = "{}";
        String sig = "sig";

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setContent(payload.getBytes());
        request.addHeader("Stripe-Signature", sig);

        Event event = mock(Event.class);
        when(event.getType()).thenReturn("checkout.session.completed");

        EventDataObjectDeserializer deserializer = mock(EventDataObjectDeserializer.class);
        when(deserializer.getObject()).thenReturn(Optional.empty());
        when(event.getDataObjectDeserializer()).thenReturn(deserializer);

        try (MockedStatic<Webhook> mock = mockStatic(Webhook.class)) {
            mock.when(() -> Webhook.constructEvent(payload, sig, "test_secret"))
                .thenReturn(event);

            ResponseEntity<String> response = controller.handleStripeWebhook(request);
            assertEquals(400, response.getStatusCodeValue());
            assertEquals("Invalid session data", response.getBody());
        }
    }

    @Test
    void handleStripeWebhook_shouldReturn200_andCallService_onValidSession() throws Exception {
        String payload = "{}";
        String sig = "sig";

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setContent(payload.getBytes());
        request.addHeader("Stripe-Signature", sig);

        Session session = mock(Session.class);
        when(session.getPaymentIntent()).thenReturn("pi_123");
        when(session.getAmountTotal()).thenReturn(1999L);
        when(session.getPaymentStatus()).thenReturn("paid");

        Event event = mock(Event.class);
        when(event.getType()).thenReturn("checkout.session.completed");

        EventDataObjectDeserializer deserializer = mock(EventDataObjectDeserializer.class);
        when(deserializer.getObject()).thenReturn(Optional.of(session));
        when(event.getDataObjectDeserializer()).thenReturn(deserializer);

        PaymentIntent intent = mock(PaymentIntent.class);
        when(intent.getMetadata()).thenReturn(Map.of("articleId", "42", "userId", "7"));

        try (
            MockedStatic<Webhook> webhookMock = mockStatic(Webhook.class);
            MockedStatic<PaymentIntent> intentMock = mockStatic(PaymentIntent.class)
        ) {
            webhookMock.when(() -> Webhook.constructEvent(payload, sig, "test_secret"))
                .thenReturn(event);
            intentMock.when(() -> PaymentIntent.retrieve("pi_123"))
                .thenReturn(intent);

            ResponseEntity<String> response = controller.handleStripeWebhook(request);
            assertEquals(200, response.getStatusCodeValue());
            assertEquals("received", response.getBody());
            verify(stripeService).setArticleSoldByArticleIdForUser(any(PaymentCreateDto.class));
        }
    }

    @Test
    void handleStripeWebhook_shouldReturn400_onInputReadFailure_simulatedOverHeader() throws Exception {
        MockHttpServletRequest request = mock(MockHttpServletRequest.class);

        // Simuliere IOException beim Lesen des InputStreams
        when(request.getInputStream()).thenThrow(new IOException("simulierter Fehler"));
        when(request.getHeader("Stripe-Signature")).thenReturn("sig");

        ResponseEntity<String> response = controller.handleStripeWebhook(request);

        assertEquals(400, response.getStatusCodeValue());
        assertEquals("Failed to read payload", response.getBody());
    }



}
