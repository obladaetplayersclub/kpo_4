package kpo_4.payment.repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import kpo_4.payment.domain.OutboxStatus;
import kpo_4.payment.domain.PaymentOutboxEntity;

public interface PaymentOutboxRepository extends JpaRepository<PaymentOutboxEntity, UUID> {
    List<PaymentOutboxEntity> findTop50ByStatusAndAvailableAtBeforeOrderByCreatedAtAsc(
            OutboxStatus status, OffsetDateTime before);
}

