package gtm.paymentsapi.client;

public class GatewayException extends RuntimeException {
    private final GatewayErrorType type;

    public GatewayException(GatewayErrorType type, String message) {
        super(message);
        this.type = type;
    }

    public GatewayException(GatewayErrorType type, String message, Throwable cause) {
        super(message, cause);
        this.type = type;

    }

    public GatewayErrorType getType(){
        return type;
    }
}
