package kpo_4.order.service;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import kpo_4.order.domain.OrderEntity;
import kpo_4.order.domain.OrderOutboxEntity;
import kpo_4.order.domain.OrderStatus;
import kpo_4.order.domain.OutboxStatus;
import kpo_4.order.dto.CreateOrderRequest;
import kpo_4.order.dto.OrderResponse;
import kpo_4.order.events.PayRequestEvent;
import kpo_4.order.events.PaymentStatus;
import kpo_4.order.events.PaymentStatusEvent;
import kpo_4.order.messaging.OrderStatusNotifier;
import kpo_4.order.repository.OrderOutboxRepository;
import kpo_4.order.repository.OrderRepository;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderOutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;
    private final OrderStatusNotifier notifier;

    public OrderService(
            OrderRepository orderRepository,
            OrderOutboxRepository outboxRepository,
            ObjectMapper objectMapper,
            OrderStatusNotifier notifier) {
        this.orderRepository = orderRepository;
        this.outboxRepository = outboxRepository;
        this.objectMapper = objectMapper;
        this.notifier = notifier;
    }

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        var order = new OrderEntity();
        order.setId(UUID.randomUUID());
        order.setUserId(UUID.randomUUID()); // генерируем UUID для совместимости
        order.setUserName(request.getUserName());
        order.setAmount(request.getAmount());
        order.setDescription(request.getDescription());
        order.setStatus(OrderStatus.NEW);

        orderRepository.save(order);
        enqueuePayRequest(order);
        var response = toResponse(order);
        notifier.notifyStatus(response);
        return response;
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> listOrders() {
        return orderRepository.findAllByOrderByCreatedAtDesc().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(UUID id) {
        return orderRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByUserName(String userName) {
        return orderRepository.findByUserNameOrderByCreatedAtDesc(userName)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public OrderResponse applyPaymentStatus(PaymentStatusEvent event) {
        return orderRepository.findById(event.getOrderId())
                .map(order -> {
                    if (event.getStatus() == PaymentStatus.SUCCESS) {
                        order.setStatus(OrderStatus.FINISHED);
                    } else {
                        order.setStatus(OrderStatus.CANCELLED);
                    }
                    orderRepository.save(order);
                    return toResponse(order);
                })
                .orElse(null);
    }

    private void enqueuePayRequest(OrderEntity order) {
        try {
            var event = new PayRequestEvent();
            event.setOrderId(order.getId());
            event.setUserName(order.getUserName());
            event.setAmount(order.getAmount());
            event.setDescription(order.getDescription());

            var payload = objectMapper.writeValueAsString(event);

            var outbox = new OrderOutboxEntity();
            outbox.setId(UUID.randomUUID());
            outbox.setAggregateId(order.getId());
            outbox.setType("ORDER_PAY_REQUEST");
            outbox.setPayload(payload);
            outbox.setStatus(OutboxStatus.NEW);
            outbox.setAvailableAt(OffsetDateTime.now());

            outboxRepository.save(outbox);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Cannot serialize pay request", e);
        }
    }

    private OrderResponse toResponse(OrderEntity entity) {
        return new OrderResponse(
                entity.getId(),
                entity.getUserId(),
                entity.getUserName(),
                entity.getAmount(),
                entity.getDescription(),
                entity.getStatus(),
                entity.getCreatedAt(),
                entity.getUpdatedAt());
    }
}
