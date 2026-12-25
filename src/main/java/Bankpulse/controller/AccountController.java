package Bankpulse.controller;

import Bankpulse.dto.*;
import Bankpulse.service.AccountService;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.List;

@RestController
@RequestMapping("/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    // Create account
    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(
            @Valid @RequestBody CreateAccountRequest request) {

        AccountResponse response = new AccountResponse(
                accountService.createAccount(request.getHolderName())
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Get all accounts
    @GetMapping
    public List<AccountResponse> getAllAccounts() {

        return accountService.getAllAccounts()
                .stream()
                .map(AccountResponse::new)
                .toList();
    }

    // Get account by ID
    @GetMapping("/{id}")
    public AccountResponse getAccountById(
            @PathVariable Long id) {

        return new AccountResponse(
                accountService.getAccountById(id)
        );
    }

    // Deposit
    @PostMapping("/{id}/deposit")
    public AccountResponse deposit(
            @PathVariable Long id,
            @Valid @RequestBody AmountRequest request) {

        return new AccountResponse(
                accountService.deposit(id, request.getAmount())
        );
    }

    // Withdraw
    @PostMapping("/{id}/withdraw")
    public AccountResponse withdraw(
            @PathVariable Long id,
            @Valid @RequestBody AmountRequest request) {

        return new AccountResponse(
                accountService.withdraw(id, request.getAmount())
        );
    }

    // Transaction history
    @GetMapping("/{id}/transactions")
    public List<TransactionResponse> getTransactions(
            @PathVariable Long id) {

        return accountService.getTransactions(id)
                .stream()
                .map(TransactionResponse::new)
                .toList();
    }

    // Transfer
    @PostMapping("/{id}/transfer")
    public AccountResponse transfer(
            @PathVariable Long id,
            @Valid @RequestBody TransferRequest request) {

        return new AccountResponse(
                accountService.transfer(
                        id,
                        request.getToAccountId(),
                        request.getAmount()
                )
        );
    }

    @GetMapping("/{id}/balance")
    public Map<String, Object> getBalance(
            @PathVariable Long id) {

        return Map.of(
                "accountId", id,
                "balance", accountService.getBalance(id)
        );
    }
}