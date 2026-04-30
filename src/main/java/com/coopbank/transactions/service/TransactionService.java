package com.coopbank.transactions.service;

import com.coopbank.transactions.api.dto.TransactionRequest;
import com.coopbank.transactions.domain.Account;
import com.coopbank.transactions.domain.Transaction;
import com.coopbank.transactions.exception.ApiException;
import com.coopbank.transactions.messaging.TransactionEventPublisher;
import com.coopbank.transactions.repository.AccountRepository;
import com.coopbank.transactions.repository.TransactionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final TransactionEventPublisher eventPublisher;

    public TransactionService(TransactionRepository transactionRepository,
                              AccountRepository accountRepository,
                              TransactionEventPublisher eventPublisher) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public Transaction persistTransaction(TransactionRequest request) {
        validateDistinctAccounts(request.sourceAccount(), request.destinationAccount());
        ensureReferenceIsUnique(request.reference());

        accountRepository.findById(request.sourceAccount())
                .orElseGet(() -> accountRepository.save(new Account(request.sourceAccount(), request.amount().multiply(java.math.BigDecimal.TEN))));
        accountRepository.findById(request.destinationAccount())
                .orElseGet(() -> accountRepository.save(new Account(request.destinationAccount(), java.math.BigDecimal.ZERO)));

        Transaction transaction = new Transaction(
                request.sourceAccount(),
                request.destinationAccount(),
                request.amount(),
                request.currency(),
                request.reference(),
                OffsetDateTime.now()
        );

        Transaction saved = transactionRepository.save(transaction);
        eventPublisher.publish(saved);
        return saved;
    }

    private void validateDistinctAccounts(String source, String destination) {
        if (source.equals(destination)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "sourceAccount and destinationAccount must be different");
        }
    }

    private void ensureReferenceIsUnique(String reference) {
        if (transactionRepository.findByReference(reference).isPresent()) {
            throw new ApiException(HttpStatus.CONFLICT, "Transaction reference already exists");
        }
    }
}
