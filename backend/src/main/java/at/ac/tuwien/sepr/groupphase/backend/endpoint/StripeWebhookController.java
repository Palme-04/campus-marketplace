package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PaymentCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.CustomStripeException;
import at.ac.tuwien.sepr.groupphase.backend.service.ArticleService;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.StripeService;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.EventDataObjectDeserializer;
import com.stripe.model.PaymentIntent;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;

import jakarta.annotation.security.PermitAll;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.Scanner;

@RestController
@RequestMapping("/api/stripe")
public class StripeWebhookController {

    private static final Logger LOGGER = LoggerFactory.getLogger(StripeWebhookController.class);

    private final StripeService stripeService;
    private final ArticleService articleService;

    public StripeWebhookController(StripeService stripeService, ArticleService articleService) {
        this.stripeService = stripeService;
        this.articleService = articleService;
    }

    @Value("${stripe.webhook.secret}")
    private String stripeWebhookSecret;

    @PermitAll
    @PostMapping("/webhook")
    public ResponseEntity<String> handleStripeWebhook(HttpServletRequest request) {
        String payload;
        String sigHeader = request.getHeader("Stripe-Signature");

        // Read payload from request body
        try (Scanner scanner = new Scanner(request.getInputStream(), StandardCharsets.UTF_8.name())) {
            payload = scanner.useDelimiter("\\A").hasNext() ? scanner.next() : "";
        } catch (IOException e) {
            LOGGER.error("Failed to read Stripe webhook payload", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Failed to read payload");
        }

        Event event;
        try {
            event = Webhook.constructEvent(payload, sigHeader, stripeWebhookSecret);
        } catch (SignatureVerificationException e) {
            LOGGER.warn("Invalid Stripe webhook signature.");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid signature");
        }

        // Handle the event
        if ("checkout.session.completed".equals(event.getType())) {
            LOGGER.info("Stripe event: checkout.session.completed");

            EventDataObjectDeserializer dataObjectDeserializer = event.getDataObjectDeserializer();
            if (dataObjectDeserializer.getObject().isPresent()) {
                Session session = (Session) dataObjectDeserializer.getObject().get();

                String paymentIntentId = session.getPaymentIntent();
                try {
                    PaymentIntent paymentIntent = PaymentIntent.retrieve(paymentIntentId);

                    int articleId = Integer.parseInt(paymentIntent.getMetadata().get("articleId"));
                    int buyerId = Integer.parseInt(paymentIntent.getMetadata().get("userId"));

                    Long cents = session.getAmountTotal();
                    double amount = cents / 100.0;
                    String status = session.getPaymentStatus();
                    LocalDateTime paidAt = LocalDateTime.now();
                    String method = "card";

                    PaymentCreateDto dto = new PaymentCreateDto(buyerId, articleId, amount, method, status, paidAt);
                    stripeService.setArticleSoldByArticleIdForUser(dto);

                } catch (StripeException e) {
                    throw new CustomStripeException(e);
                }
            } else {
                LOGGER.warn("Failed to deserialize Stripe session object.");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid session data");
            }
        } else {
            LOGGER.info("Received unhandled Stripe event type: {}", event.getType());
        }

        return ResponseEntity.ok("received");
    }
}
