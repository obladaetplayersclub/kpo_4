package kpo_4.order.messaging;

import java.util.UUID;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import kpo_4.order.domain.OrderStatus;
import kpo_4.order.dto.OrderResponse;

@Component
public class OrderStatusNotifier {

    private final SimpMessagingTemplate messagingTemplate;

    public OrderStatusNotifier(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void notifyStatus(OrderResponse order) {
        String destination = "/topic/orders/" + order.getId();
        messagingTemplate.convertAndSend(destination, order);
    }

    public void notifyStatus(UUID orderId, OrderStatus status, String description) {
        messagingTemplate.convertAndSend(
                "/topic/orders/" + orderId,
                new StatusPayload(orderId, status, description));
    }

    public record StatusPayload(UUID orderId, OrderStatus status, String description) {}
}

