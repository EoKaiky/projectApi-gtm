package gtm.paymentsapi.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record GatewayPaymentResponse(
        String id,
        String status,
        @JsonProperty("pix_code") String pixCode
) {
}
