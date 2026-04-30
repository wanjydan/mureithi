package com.coopbank.transactions.api;

import com.coopbank.transactions.api.dto.BalanceResponse;
import com.coopbank.transactions.api.dto.TransactionResponse;
import com.coopbank.transactions.api.dto.TransferRequest;
import com.coopbank.transactions.domain.Transaction;
import com.coopbank.transactions.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping("/transfer")
    public TransactionResponse transfer(@Valid @RequestBody TransferRequest request) {
        Transaction transaction = accountService.transfer(request);
        return new TransactionResponse(
                transaction.getId(),
                transaction.getSourceAccount(),
                transaction.getDestinationAccount(),
                transaction.getAmount(),
                transaction.getCurrency(),
                transaction.getReference(),
                transaction.getCreatedAt()
        );
    }

    @GetMapping("/{accountNumber}/balance")
    public BalanceResponse getBalance(@PathVariable String accountNumber) {
        return accountService.getFormattedBalance(accountNumber);
    }
}
