package com.example.transfer_demo.accounts;

/** Unchecked: extends RuntimeException. */
public class AccountFrozenException extends RuntimeException {

    public AccountFrozenException(Long accountId) {
        super("Account " + accountId + " is frozen");
    }
}
