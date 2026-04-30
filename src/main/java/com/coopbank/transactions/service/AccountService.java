package com.coopbank.transactions.service;

import com.coopbank.transactions.api.dto.BalanceResponse;
import com.coopbank.transactions.api.dto.TransferRequest;
import com.coopbank.transactions.domain.Account;
import com.coopbank.transactions.domain.Transaction;
import com.coopbank.transactions.exception.ApiException;
import com.coopbank.transactions.messaging.TransactionEventPublisher;
import com.coopbank.transactions.repository.AccountRepository;
import com.coopbank.transactions.repository.TransactionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.OffsetDateTime;
import java.util.Locale;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final TransactionEventPublisher eventPublisher;

    public AccountService(AccountRepository accountRepository,
                          TransactionRepository transactionRepository,
                          TransactionEventPublisher eventPublisher) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public Transaction transfer(TransferRequest request) {
        if (request.fromAccount().equals(request.toAccount())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "fromAccount and toAccount must be different");
        }

        if (transactionRepository.findByReference(request.reference()).isPresent()) {
            throw new ApiException(HttpStatus.CONFLICT, "Transfer reference already exists");
        }

        Account source = accountRepository.findById(request.fromAccount())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Source account not found"));
        Account destination = accountRepository.findById(request.toAccount())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Destination account not found"));

        if (source.getBalance().compareTo(request.amount()) < 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Insufficient funds");
        }

        source.setBalance(source.getBalance().subtract(request.amount()));
        destination.setBalance(destination.getBalance().add(request.amount()));
        accountRepository.save(source);
        accountRepository.save(destination);

        Transaction transaction = new Transaction(
                request.fromAccount(),
                request.toAccount(),
                request.amount(),
                "KES",
                request.reference(),
                OffsetDateTime.now()
        );
        Transaction saved = transactionRepository.save(transaction);
        eventPublisher.publish(saved);

        return saved;
    }

    @Transactional(readOnly = true)
    public BalanceResponse getFormattedBalance(String accountNumber) {
        Account account = accountRepository.findById(accountNumber)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Account not found"));

        String formatted = NumberFormat.getCurrencyInstance(new Locale("en", "KE"))
                .format(account.getBalance() == null ? BigDecimal.ZERO : account.getBalance());

        return new BalanceResponse(account.getAccountNumber(), formatted, "KES");
    }
}
