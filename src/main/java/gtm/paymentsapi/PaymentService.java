package gtm.paymentsapi.service;

import gtm.paymentsapi.client.GatewayErrorType;
import gtm.paymentsapi.client.GatewayException;
import gtm.paymentsapi.client.GatewayPaymentRequest;
import gtm.paymentsapi.client.GatewayPaymentResponse;
import gtm.paymentsapi.client.PaymentGatewayClient;
import gtm.paymentsapi.domain.Payment;
import gtm.paymentsapi.domain.PaymentMethod;
import gtm.paymentsapi.domain.PaymentStatus;
import gtm.paymentsapi.dto.CreatePaymentRequest;
import gtm.paymentsapi.exception.IdempotencyKeyConflictException;
import gtm.paymentsapi.exception.PaymentNotFoundException;
import gtm.paymentsapi.repository.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.UUID;

/**
 * Esta classe NÃO usa @Transactional de propósito: a chamada HTTP ao gateway
 * não pode segurar uma transação de banco aberta. Cada operação do repositório
 * roda na sua própria transação curta.
 */
@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);
    private static final String DEFAULT_CURRENCY = "BRL";

    private final PaymentRepository repository;
    private final PaymentGatewayClient gateway;

    public PaymentService(PaymentRepository repository, PaymentGatewayClient gateway) {
        this.repository = repository;
        this.gateway = gateway;
    }

    public Payment create(CreatePaymentRequest request, String idempotencyKey) {
        if (idempotencyKey != null) {
            var existing = repository.findByIdempotencyKey(idempotencyKey);
            if (existing.isPresent()) {
                return replay(existing.get(), request);
            }
        }

        Payment payment = new Payment(request.amount(), DEFAULT_CURRENCY, PaymentMethod.PIX,
                request.reference(), request.description(), idempotencyKey);

        try {
            repository.saveAndFlush(payment);
        } catch (DataIntegrityViolationException ex) {
            if (idempotencyKey == null) {
                throw ex;
            }
            // outra requisição com a mesma chave gravou primeiro
            return replay(repository.findByIdempotencyKey(idempotencyKey).orElseThrow(() -> ex), request);
        }

        try {
            GatewayPaymentResponse response = gateway.createPayment(new GatewayPaymentRequest(
                    payment.getAmount(),
                    payment.getCurrency(),
                    payment.getReference(),
                    payment.getDescription(),
                    "pix",
                    request.simulatedStatus() == null ? null : request.simulatedStatus().toGatewayValue()));

            payment.applyGatewayResult(response.id(), mapStatus(response.status()), response.pixCode());
        } catch (GatewayException ex) {
            log.warn("Payment {} failed at gateway: {}", payment.getId(), ex.getType());
            payment.markAsFailed("Gateway error: " + ex.getType());
            repository.save(payment);
            throw ex;
        }

        return repository.save(payment);
    }

    public Payment getById(UUID id) {
        return repository.findById(id).orElseThrow(() -> new PaymentNotFoundException(id));
    }

    public Payment cancel(UUID id) {
        Payment payment = getById(id);

        payment.cancel(); // valida a transição em memória; lança exceção se não for permitida

        if (payment.getExternalId() != null) {
            gateway.cancelPayment(payment.getExternalId());
        }
        return repository.save(payment);
    }

    private Payment replay(Payment existing, CreatePaymentRequest request) {
        boolean sameRequest = existing.getAmount().compareTo(request.amount()) == 0
                && existing.getReference().equals(request.reference());
        if (!sameRequest) {
            throw new IdempotencyKeyConflictException();
        }
        return existing;
    }

    private PaymentStatus mapStatus(String gatewayStatus) {
        try {
            return PaymentStatus.valueOf(gatewayStatus.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new GatewayException(GatewayErrorType.UNEXPECTED,
                    "Unknown status returned by gateway: " + gatewayStatus, ex);
        }
    }
}