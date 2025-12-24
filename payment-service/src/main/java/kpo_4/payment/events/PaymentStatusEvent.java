package kpo_4.payment.events;

import java.util.UUID;


public class PaymentStatusEvent {
    private UUID orderId;
    private PaymentStatus status;
    private String reason;

    public PaymentStatusEvent() {
    }

    public PaymentStatusEvent(UUID orderId, PaymentStatus status, String reason) {
        this.orderId = orderId;
        this.status = status;
        this.reason = reason;
    }

    public UUID getOrderId() {
        return orderId;
    }

    public void setOrderId(UUID orderId) {
        this.orderId = orderId;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public void setStatus(PaymentStatus status) {
        this.status = status;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}

