package gtm.paymentsapi.domain;

import java.util.UUID;

public class InvalidStatusTransitionException extends RuntimeException {

    public InvalidStatusTransitionException(UUID paymentId, PaymentStatus from, PaymentStatus to) {
        super("Payment %s cannot change from %s to %s".formatted(paymentId, from, to));
    }
}