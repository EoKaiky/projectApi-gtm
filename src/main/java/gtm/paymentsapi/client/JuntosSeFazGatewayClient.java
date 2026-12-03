package gtm.paymentsapi.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.net.SocketTimeoutException;
import java.net.http.HttpTimeoutException;
import java.util.Map;
import java.util.function.Supplier;

@Component
public class JuntosSeFazGatewayClient implements PaymentGatewayClient {

    private static final Logger log = LoggerFactory.getLogger(JuntosSeFazGatewayClient.class);

    private final RestClient restClient;

    public JuntosSeFazGatewayClient(RestClient gatewayRestClient) {
        this.restClient = gatewayRestClient;
    }

    @Override
    public GatewayPaymentResponse createPayment(GatewayPaymentRequest request) {
        return execute("create payment", () -> restClient.post()
                .uri("/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(GatewayPaymentResponse.class));
    }

    @Override
    public GatewayPaymentResponse cancelPayment(String externalId) {
        return execute("cancel payment", () -> restClient.post()
                .uri("/payments/{id}/cancel", externalId)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("reason", "cancelled_by_api"))
                .retrieve()
                .body(GatewayPaymentResponse.class));
    }

    private GatewayPaymentResponse execute(String operation, Supplier<GatewayPaymentResponse> call) {
        try {
            GatewayPaymentResponse response = call.get();
            if (response == null || response.id() == null || response.status() == null) {
                throw new GatewayException(GatewayErrorType.UNEXPECTED,
                        "Gateway returned an incomplete response");
            }
            return response;
        } catch (RestClientResponseException ex) {
            throw translate(operation, ex);
        } catch (ResourceAccessException ex) {
            if (isTimeout(ex)) {
                log.warn("Gateway call '{}' timed out", operation);
                throw new GatewayException(GatewayErrorType.TIMEOUT, "Gateway timed out", ex);
            }
            log.warn("Gateway call '{}' failed: connection error", operation);
            throw new GatewayException(GatewayErrorType.UNAVAILABLE, "Gateway is unreachable", ex);
        }
    }

    private GatewayException translate(String operation, RestClientResponseException ex) {
        int status = ex.getStatusCode().value();
        log.warn("Gateway call '{}' returned HTTP {}", operation, status);

        GatewayErrorType type = switch (status) {
            case 401 -> GatewayErrorType.UNAUTHORIZED;
            case 429 -> GatewayErrorType.RATE_LIMITED;
            case 400, 413, 422 -> GatewayErrorType.INVALID_REQUEST;
            default -> status >= 500 ? GatewayErrorType.UNAVAILABLE : GatewayErrorType.UNEXPECTED;
        };
        return new GatewayException(type, "Gateway responded with HTTP " + status, ex);
    }

    private boolean isTimeout(Throwable ex) {
        for (Throwable t = ex; t != null; t = t.getCause()) {
            if (t instanceof SocketTimeoutException || t instanceof HttpTimeoutException) {
                return true;
            }
        }
        return false;
    }
}