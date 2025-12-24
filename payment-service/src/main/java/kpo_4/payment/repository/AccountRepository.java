package kpo_4.payment.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import kpo_4.payment.domain.AccountEntity;

public interface AccountRepository extends JpaRepository<AccountEntity, UUID> {
    
    Optional<AccountEntity> findByName(String name);
    
    List<AccountEntity> findAllByOrderByCreatedAtDesc();
}
