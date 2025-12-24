package kpo_4.payment.messaging;

import java.time.OffsetDateTime;
import java.util.List;
import kpo_4.payment.domain.OutboxStatus;
import kpo_4.payment.domain.PaymentOutboxEntity;
import kpo_4.payment.repository.PaymentOutboxRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class OutboxPublisher {

    private static final Logger log = LoggerFactory.getLogger(OutboxPublisher.class);
    private final PaymentOutboxRepository outboxRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final String statusTopic;

    public OutboxPublisher(
            PaymentOutboxRepository outboxRepository,
            KafkaTemplate<String, String> kafkaTemplate,
            @Value("${app.kafka.topics.payment-status}") String statusTopic) {
        this.outboxRepository = outboxRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.statusTopic = statusTopic;
    }

    @Scheduled(fixedDelayString = "2000")
    @Transactional
    public void publish() {
        List<PaymentOutboxEntity> batch = outboxRepository
                .findTop50ByStatusAndAvailableAtBeforeOrderByCreatedAtAsc(
                        OutboxStatus.NEW, OffsetDateTime.now());

        for (PaymentOutboxEntity item : batch) {
            try {
                kafkaTemplate.send(statusTopic, item.getId().toString(), item.getPayload()).get();
                item.setStatus(OutboxStatus.SENT);
                item.setLastError(null);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.warn("Interrupted sending payment outbox id={}", item.getId(), e);
                item.setStatus(OutboxStatus.FAILED);
                item.setRetries(item.getRetries() + 1);
                item.setLastError(e.getMessage());
                item.setAvailableAt(OffsetDateTime.now().plusSeconds(5));
                break;
            } catch (Exception e) {
                log.warn("Failed to send payment outbox id={} error={}", item.getId(), e.getMessage());
                item.setStatus(OutboxStatus.FAILED);
                item.setRetries(item.getRetries() + 1);
                item.setLastError(e.getMessage());
                item.setAvailableAt(OffsetDateTime.now().plusSeconds(5));
            }
        }

        outboxRepository.saveAll(batch);
    }
}

