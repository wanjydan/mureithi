package com.coopbank.transactions.config;

import com.coopbank.transactions.domain.Account;
import com.coopbank.transactions.repository.AccountRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.List;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedAccounts(AccountRepository accountRepository) {
        return args -> {
            if (accountRepository.count() == 0) {
                accountRepository.saveAll(List.of(
                        new Account("100001", new BigDecimal("10000.00")),
                        new Account("100002", new BigDecimal("5000.00")),
                        new Account("100003", new BigDecimal("2500.00"))
                ));
            }
        };
    }
}
