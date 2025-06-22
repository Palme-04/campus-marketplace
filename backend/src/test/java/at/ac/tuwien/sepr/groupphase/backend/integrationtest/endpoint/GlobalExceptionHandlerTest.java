package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.exceptionhandler.GlobalExceptionHandler;
import at.ac.tuwien.sepr.groupphase.backend.exception.*;
import com.stripe.exception.AuthenticationException;
import com.stripe.exception.CardException;
import com.stripe.exception.InvalidRequestException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.web.context.request.WebRequest;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    @Test
    void handleNotFound_shouldReturn404() {
        WebRequest request = mock(WebRequest.class);
        NotFoundException ex = new NotFoundException("not found");
        ResponseEntity<?> response = handler.handleNotFound(ex, request);
        assertEquals(404, response.getStatusCodeValue());
        assertEquals("not found", response.getBody());
    }

    @Test
    void handleIllegalArgument_shouldReturn400() {
        IllegalArgumentException ex = new IllegalArgumentException("field1 missing\nfield2 invalid");
        ResponseEntity<?> response = handler.handleIllegalArgument(ex);
        assertEquals(400, response.getStatusCodeValue());
        Map<?, ?> body = (Map<?, ?>) response.getBody();
        assertTrue(((Iterable<?>) body.get("errors")).iterator().hasNext());
    }

    @Test
    void handleValidation_shouldReturn400() {
        ValidationException ex = new ValidationException("email required\nusername too short");
        ResponseEntity<?> response = handler.handleValidation(ex);
        assertEquals(400, response.getStatusCodeValue());
        Map<?, ?> body = (Map<?, ?>) response.getBody();
        assertTrue(((Iterable<?>) body.get("errors")).iterator().hasNext());
    }

    @Test
    void handleUserAlreadyTaken_shouldReturn409() {
        UserAlreadyTakenException ex = new UserAlreadyTakenException("username taken");
        ResponseEntity<?> response = handler.handleUserAlreadyTaken(ex);
        assertEquals(409, response.getStatusCodeValue());
        assertEquals("username taken", response.getBody());
    }

    @Test
    void handleArticleUnavailable_shouldReturn409() {
        ArticleUnavailibleException ex = new ArticleUnavailibleException("article sold");
        ResponseEntity<?> response = handler.handleStripeException(ex);
        assertEquals(409, response.getStatusCodeValue());
        assertEquals("article sold", response.getBody());
    }

    @Test
    void handleBadCredentials_shouldReturn401() {
        BadCredentialsException ex = new BadCredentialsException("bad login");
        ResponseEntity<?> response = handler.handleBadCredentials(ex);
        assertEquals(401, response.getStatusCodeValue());
        assertEquals("bad login", response.getBody());
    }

    @Test
    void handleDisabled_shouldReturn403() {
        DisabledException ex = new DisabledException("user is disabled");
        ResponseEntity<?> response = handler.handleDisabledException(ex);
        assertEquals(403, response.getStatusCodeValue());
        assertEquals("Account is disabled.", response.getBody());
    }

    @Test
    void handleStripeException_shouldMapStripeTypesCorrectly() {
        // CardException → 402
        CustomStripeException ex = new CustomStripeException(new CardException("card failed", null, null, null, null, null, 402, null));
        ResponseEntity<?> response = handler.handleStripeException(ex);
        assertEquals(402, response.getStatusCodeValue());
        assertTrue(((String) response.getBody()).startsWith("Stripe error: "));

        // InvalidRequestException → 400
        ex = new CustomStripeException(new InvalidRequestException("invalid", null, null, null, 400, null));
        response = handler.handleStripeException(ex);
        assertEquals(400, response.getStatusCodeValue());

        // AuthenticationException → 401
        ex = new CustomStripeException(new AuthenticationException("auth", null, null, 401, null));
        response = handler.handleStripeException(ex);
        assertEquals(401, response.getStatusCodeValue());


    }

}
