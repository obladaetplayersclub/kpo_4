package kpo_4.order.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import kpo_4.order.domain.OrderEntity;

public interface OrderRepository extends JpaRepository<OrderEntity, UUID> {
    
    List<OrderEntity> findByUserNameOrderByCreatedAtDesc(String userName);
    
    List<OrderEntity> findAllByOrderByCreatedAtDesc();
}
