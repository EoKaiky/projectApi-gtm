package gtm.paymentsapi.client;

public interface PaymentGatewayClient {

    GatewayPaymentResponse createPayment(GatewayPaymentRequest request);

    GatewayPaymentResponse cancelPayment(String externalId);
}
