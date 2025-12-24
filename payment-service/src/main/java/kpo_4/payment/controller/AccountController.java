package kpo_4.payment.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import kpo_4.payment.dto.AccountResponse;
import kpo_4.payment.dto.CreateAccountRequest;
import kpo_4.payment.dto.DepositRequest;
import kpo_4.payment.service.AccountService;

@RestController
@RequestMapping("/accounts")
@CrossOrigin(origins = "*")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    public ResponseEntity<AccountResponse> create(@Valid @RequestBody CreateAccountRequest request) {
        return ResponseEntity.ok(accountService.createAccount(request));
    }

    @GetMapping
    public ResponseEntity<List<AccountResponse>> list() {
        return ResponseEntity.ok(accountService.listAll());
    }

    @GetMapping("/{userId}")
    public ResponseEntity<AccountResponse> get(@PathVariable UUID userId) {
        return ResponseEntity.ok(accountService.get(userId));
    }

    @GetMapping("/name/{name}")
    public ResponseEntity<AccountResponse> getByName(@PathVariable String name) {
        return ResponseEntity.ok(accountService.getByName(name));
    }

    @PostMapping("/{userId}/deposit")
    public ResponseEntity<AccountResponse> deposit(
            @PathVariable UUID userId,
            @Valid @RequestBody DepositRequest request) {
        return ResponseEntity.ok(accountService.deposit(userId, request));
    }

    @PostMapping("/name/{name}/deposit")
    public ResponseEntity<AccountResponse> depositByName(
            @PathVariable String name,
            @Valid @RequestBody DepositRequest request) {
        return ResponseEntity.ok(accountService.depositByName(name, request));
    }
}
