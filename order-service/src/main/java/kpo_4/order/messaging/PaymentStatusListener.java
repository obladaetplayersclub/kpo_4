package kpo_4.order.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

import kpo_4.order.events.PaymentStatusEvent;
import kpo_4.order.service.OrderService;

@Component
public class PaymentStatusListener {

    private static final Logger log = LoggerFactory.getLogger(PaymentStatusListener.class);
    private final OrderService orderService;
    private final ObjectMapper objectMapper;
    private final OrderStatusNotifier notifier;

    public PaymentStatusListener(OrderService orderService, ObjectMapper objectMapper, OrderStatusNotifier notifier) {
        this.orderService = orderService;
        this.objectMapper = objectMapper;
        this.notifier = notifier;
    }

    @KafkaListener(topics = "${app.kafka.topics.payment-status}", groupId = "${spring.kafka.consumer.group-id}")
    public void onMessage(@Payload String payload) {
        try {
            var event = objectMapper.readValue(payload, PaymentStatusEvent.class);
            var updated = orderService.applyPaymentStatus(event);
            if (updated != null) {
                notifier.notifyStatus(updated);
            }
        } catch (Exception e) {
            log.warn("Failed to process payment status payload={}", payload, e);
        }
    }
}

