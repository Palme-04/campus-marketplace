package at.ac.tuwien.sepr.groupphase.backend.exception;

import com.stripe.exception.StripeException;

public class CustomStripeException extends RuntimeException {
    public CustomStripeException(StripeException ex) {
        super(ex);
    }
}
