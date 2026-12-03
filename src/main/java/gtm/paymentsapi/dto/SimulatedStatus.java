package gtm.paymentsapi.dto;

import java.util.Locale;

public enum SimulatedStatus {
    PENDING, APPROVED, DECLINED, FAILED;

    public String toGatewayValue() {
        return name().toLowerCase(Locale.ROOT);
    }
}
