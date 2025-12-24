package kpo_4.payment.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import kpo_4.payment.domain.AccountEntity;
import kpo_4.payment.dto.AccountResponse;
import kpo_4.payment.dto.CreateAccountRequest;
import kpo_4.payment.dto.DepositRequest;
import kpo_4.payment.repository.AccountRepository;

@Service
public class AccountService {

    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Transactional
    public AccountResponse createAccount(CreateAccountRequest request) {
        // Проверяем, не существует ли уже аккаунт с таким именем
        if (accountRepository.findByName(request.getName()).isPresent()) {
            throw new IllegalStateException("Account with name '" + request.getName() + "' already exists");
        }
        
        var account = new AccountEntity();
        account.setUserId(UUID.randomUUID());
        account.setName(request.getName());
        account.setBalance(BigDecimal.ZERO);
        try {
            accountRepository.save(account);
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException("Account already exists");
        }
        return toResponse(account);
    }

    @Transactional
    public AccountResponse deposit(UUID userId, DepositRequest request) {
        var account = accountRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
        account.setBalance(account.getBalance().add(request.getAmount()));
        accountRepository.save(account);
        return toResponse(account);
    }

    @Transactional
    public AccountResponse depositByName(String name, DepositRequest request) {
        var account = accountRepository.findByName(name)
                .orElseThrow(() -> new IllegalArgumentException("Account with name '" + name + "' not found"));
        account.setBalance(account.getBalance().add(request.getAmount()));
        accountRepository.save(account);
        return toResponse(account);
    }

    @Transactional(readOnly = true)
    public AccountResponse get(UUID userId) {
        return accountRepository.findById(userId)
                .map(this::toResponse)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
    }

    @Transactional(readOnly = true)
    public AccountResponse getByName(String name) {
        return accountRepository.findByName(name)
                .map(this::toResponse)
                .orElseThrow(() -> new IllegalArgumentException("Account with name '" + name + "' not found"));
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> listAll() {
        return accountRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public AccountResponse toResponse(AccountEntity entity) {
        return new AccountResponse(
                entity.getUserId(),
                entity.getName(),
                entity.getBalance(),
                entity.getCreatedAt(),
                entity.getUpdatedAt());
    }
}
