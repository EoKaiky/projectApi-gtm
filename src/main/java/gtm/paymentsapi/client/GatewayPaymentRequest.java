package gtm.paymentsapi.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record GatewayPaymentRequest(
    BigDecimal amount,
    String currency,
    String reference,
    String description,
    String method,
    String status
){
}
