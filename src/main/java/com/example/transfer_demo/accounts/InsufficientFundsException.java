package com.example.transfer_demo.accounts;

import java.math.BigDecimal;

/**
 * Checked: extends Exception, so every caller must catch it or declare it.
 * Arguably an expected business outcome so should be checked
 */
public class InsufficientFundsException extends Exception {

    public InsufficientFundsException(Long accountId, BigDecimal balance, BigDecimal requested) {
        super("Account " + accountId + " has " + balance + ", cannot debit " + requested);
    }
}
