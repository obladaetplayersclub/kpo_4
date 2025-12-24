package kpo_4.payment.service;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import kpo_4.payment.domain.AccountEntity;
import kpo_4.payment.domain.InboxStatus;
import kpo_4.payment.domain.OutboxStatus;
import kpo_4.payment.domain.PaymentInboxEntity;
import kpo_4.payment.domain.PaymentOutboxEntity;
import kpo_4.payment.events.PayRequestEvent;
import kpo_4.payment.events.PaymentStatus;
import kpo_4.payment.events.PaymentStatusEvent;
import kpo_4.payment.repository.AccountRepository;
import kpo_4.payment.repository.PaymentInboxRepository;
import kpo_4.payment.repository.PaymentOutboxRepository;

@Service
public class PaymentProcessingService {

    private final PaymentInboxRepository inboxRepository;
    private final PaymentOutboxRepository outboxRepository;
    private final AccountRepository accountRepository;
    private final ObjectMapper objectMapper;

    public PaymentProcessingService(
            PaymentInboxRepository inboxRepository,
            PaymentOutboxRepository outboxRepository,
            AccountRepository accountRepository,
            ObjectMapper objectMapper) {
        this.inboxRepository = inboxRepository;
        this.outboxRepository = outboxRepository;
        this.accountRepository = accountRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public void handlePayRequest(String payload, UUID messageId) {
        Optional<PaymentInboxEntity> existing = inboxRepository.findByMessageId(messageId);
        if (existing.isPresent() && existing.get().getStatus() == InboxStatus.PROCESSED) {
            return; // idempotent
        }

        PayRequestEvent event = deserialize(payload);
        PaymentInboxEntity inbox = existing.orElseGet(() -> {
            var e = new PaymentInboxEntity();
            e.setMessageId(messageId);
            e.setPayload(payload);
            e.setStatus(InboxStatus.NEW);
            e.setRetries(0);
            return e;
        });

        PaymentStatusEvent resultEvent = processEvent(event);

        inbox.setStatus(InboxStatus.PROCESSED);
        inbox.setProcessedAt(OffsetDateTime.now());
        inboxRepository.save(inbox);

        enqueueStatus(resultEvent);
    }

    private PayRequestEvent deserialize(String payload) {
        try {
            return objectMapper.readValue(payload, PayRequestEvent.class);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Cannot parse pay request", e);
        }
    }

    private PaymentStatusEvent processEvent(PayRequestEvent event) {
        try {
            AccountEntity account = accountRepository.findByName(event.getUserName())
                    .orElseThrow(() -> new IllegalStateException("Account with name '" + event.getUserName() + "' not found"));
            
            BigDecimal after = account.getBalance().subtract(event.getAmount());
            if (after.signum() < 0) {
                return new PaymentStatusEvent(event.getOrderId(), PaymentStatus.FAILED, "Not enough funds");
            }
            account.setBalance(after);
            accountRepository.save(account);
            return new PaymentStatusEvent(event.getOrderId(), PaymentStatus.SUCCESS, null);
        } catch (IllegalStateException ex) {
            return new PaymentStatusEvent(event.getOrderId(), PaymentStatus.FAILED, ex.getMessage());
        } catch (OptimisticLockingFailureException ex) {
            return new PaymentStatusEvent(event.getOrderId(), PaymentStatus.FAILED, "Concurrent update, retry later");
        }
    }

    private void enqueueStatus(PaymentStatusEvent event) {
        try {
            String payload = objectMapper.writeValueAsString(event);
            var outbox = new PaymentOutboxEntity();
            outbox.setId(UUID.randomUUID());
            outbox.setPayload(payload);
            outbox.setStatus(OutboxStatus.NEW);
            outbox.setAvailableAt(OffsetDateTime.now());
            outboxRepository.save(outbox);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Cannot serialize status event", e);
        }
    }
}
