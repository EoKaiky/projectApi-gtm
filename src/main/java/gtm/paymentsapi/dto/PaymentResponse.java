package gtm.paymentsapi.dto;

import gtm.paymentsapi.domain.Payment;
import gtm.paymentsapi.domain.PaymentMethod;
import gtm.paymentsapi.domain.PaymentStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PaymentResponse(
        UUID id,
        String gatewayPaymentId,
        String reference,
        String description,
        BigDecimal amount,
        String currency,
        PaymentMethod method,
        PaymentStatus status,
        String pixCode,
        String failureReason,
        Instant createdAt,
        Instant updateAt
) {
    public static PaymentResponse from(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getExternalId(),
                payment.getReference(),
                payment.getDescription(),
                payment.getAmount(),
                payment.getCurrency(),
                payment.getMethod(),
                payment.getStatus(),
                payment.getPixCode(),
                payment.getFailureReason(),
                payment.getCreatedAt(),
                payment.getUpdatedAt()
        );
    }
}
