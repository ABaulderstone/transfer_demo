package com.example.transfer_demo.accounts;

import java.math.BigDecimal;

public record AccountResponse(Long id, Long clientId, BigDecimal balance, AccountStatus status) {

    public static AccountResponse from(Account account) {
        return new AccountResponse(account.getId(), account.getClient().getId(),
                account.getBalance(), account.getStatus());
    }
}
