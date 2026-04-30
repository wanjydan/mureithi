package com.coopbank.transactions.api.dto;

public record BalanceResponse(
        String accountNumber,
        String formattedBalance,
        String currency
) {
}
