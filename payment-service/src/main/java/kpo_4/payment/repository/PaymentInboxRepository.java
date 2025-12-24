package kpo_4.payment.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import kpo_4.payment.domain.InboxStatus;
import kpo_4.payment.domain.PaymentInboxEntity;

public interface PaymentInboxRepository extends JpaRepository<PaymentInboxEntity, UUID> {
    Optional<PaymentInboxEntity> findByMessageId(UUID messageId);
    long countByStatus(InboxStatus status);
}

