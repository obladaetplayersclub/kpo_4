package kpo_4.payment.events;

import java.math.BigDecimal;
import java.util.UUID;

public class PayRequestEvent {
    private UUID orderId;
    private String userName;
    private BigDecimal amount;
    private String description;

    public PayRequestEvent() {
    }

    public PayRequestEvent(UUID orderId, String userName, BigDecimal amount, String description) {
        this.orderId = orderId;
        this.userName = userName;
        this.amount = amount;
        this.description = description;
    }

    public UUID getOrderId() {
        return orderId;
    }

    public void setOrderId(UUID orderId) {
        this.orderId = orderId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
