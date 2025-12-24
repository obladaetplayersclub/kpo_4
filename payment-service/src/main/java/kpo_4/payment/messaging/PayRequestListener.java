package kpo_4.payment.messaging;

import java.util.UUID;
import kpo_4.payment.service.PaymentProcessingService;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PayRequestListener {

    private static final Logger log = LoggerFactory.getLogger(PayRequestListener.class);
    private final PaymentProcessingService paymentProcessingService;

    public PayRequestListener(PaymentProcessingService paymentProcessingService) {
        this.paymentProcessingService = paymentProcessingService;
    }

    @KafkaListener(topics = "${app.kafka.topics.order-pay-request}", groupId = "${spring.kafka.consumer.group-id}")
    public void onMessage(ConsumerRecord<String, String> record) {
        try {
            UUID messageId = UUID.fromString(record.key());
            paymentProcessingService.handlePayRequest(record.value(), messageId);
        } catch (Exception e) {
            log.warn("Failed to process pay request key={} payload={}", record.key(), record.value(), e);
        }
    }
}

