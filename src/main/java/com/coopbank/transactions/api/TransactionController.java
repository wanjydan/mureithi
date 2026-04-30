package com.coopbank.transactions.api;

import com.coopbank.transactions.api.dto.TransactionRequest;
import com.coopbank.transactions.api.dto.TransactionResponse;
import com.coopbank.transactions.domain.Transaction;
import com.coopbank.transactions.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse createTransaction(@Valid @RequestBody TransactionRequest request) {
        Transaction transaction = transactionService.persistTransaction(request);
        return toResponse(transaction);
    }

    private TransactionResponse toResponse(Transaction transaction) {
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
}
