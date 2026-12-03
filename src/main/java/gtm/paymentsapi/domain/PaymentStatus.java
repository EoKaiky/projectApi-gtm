package gtm.paymentsapi.domain;

public enum PaymentStatus {
    PENDING, APROVED, DECLINED, FAILED, CANCELLED;

    public boolean canTransitionTo(PaymentStatus target){
        return  this == PENDING && target != PENDING;
    }
}
