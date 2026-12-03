package gtm.paymentsapi.exception;

public class IdempotencyKeyConflictException extends RuntimeException {

    public IdempotencyKeyConflictException() {
        super("Idempotency key was already use with a different request");
    }

}
