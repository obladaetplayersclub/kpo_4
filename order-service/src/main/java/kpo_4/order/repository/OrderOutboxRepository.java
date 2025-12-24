package kpo_4.order.repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import kpo_4.order.domain.OrderOutboxEntity;
import kpo_4.order.domain.OutboxStatus;

public interface OrderOutboxRepository extends JpaRepository<OrderOutboxEntity, UUID> {
    List<OrderOutboxEntity> findTop50ByStatusAndAvailableAtBeforeOrderByCreatedAtAsc(
            OutboxStatus status, OffsetDateTime before);
}

