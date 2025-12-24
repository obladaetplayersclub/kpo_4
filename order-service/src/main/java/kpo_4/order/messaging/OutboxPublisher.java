package kpo_4.order.messaging;

import java.time.OffsetDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import kpo_4.order.domain.OrderOutboxEntity;
import kpo_4.order.domain.OutboxStatus;
import kpo_4.order.repository.OrderOutboxRepository;

@Component
public class OutboxPublisher {

    private static final Logger log = LoggerFactory.getLogger(OutboxPublisher.class);

    private final OrderOutboxRepository outboxRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final String payRequestTopic;

    public OutboxPublisher(
            OrderOutboxRepository outboxRepository,
            KafkaTemplate<String, String> kafkaTemplate,
            @Value("${app.kafka.topics.order-pay-request}") String payRequestTopic) {
        this.outboxRepository = outboxRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.payRequestTopic = payRequestTopic;
    }

    @Scheduled(fixedDelayString = "2000")
    @Transactional
    public void publish() {
        List<OrderOutboxEntity> batch = outboxRepository
                .findTop50ByStatusAndAvailableAtBeforeOrderByCreatedAtAsc(
                        OutboxStatus.NEW, OffsetDateTime.now());

        for (OrderOutboxEntity item : batch) {
            try {
                kafkaTemplate.send(payRequestTopic, item.getAggregateId().toString(), item.getPayload()).get();
                item.setStatus(OutboxStatus.SENT);
                item.setLastError(null);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.warn("Interrupted sending outbox id={}", item.getId(), e);
                item.setStatus(OutboxStatus.FAILED);
                item.setRetries(item.getRetries() + 1);
                item.setLastError(e.getMessage());
                item.setAvailableAt(OffsetDateTime.now().plusSeconds(5));
                break;
            } catch (Exception e) {
                log.warn("Failed to send outbox id={} error={}", item.getId(), e.getMessage());
                item.setStatus(OutboxStatus.FAILED);
                item.setRetries(item.getRetries() + 1);
                item.setLastError(e.getMessage());
                item.setAvailableAt(OffsetDateTime.now().plusSeconds(5));
            }
        }

        outboxRepository.saveAll(batch);
    }
}

