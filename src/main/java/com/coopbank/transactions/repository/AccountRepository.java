package com.coopbank.transactions.repository;

import com.coopbank.transactions.domain.Account;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account, String> {
}
