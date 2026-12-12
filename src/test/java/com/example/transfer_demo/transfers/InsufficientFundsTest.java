package com.example.transfer_demo.transfers;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.example.transfer_demo.accounts.InsufficientFundsException;
import com.example.transfer_demo.support.IntegrationTest;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InsufficientFundsTest extends IntegrationTest {

    @Autowired
    TransferService transferService;

    @Test
    void notEnoughMoneyLeavesNoTrace() {
        Long client = newClient("Joe Citizen");
        Long from = newAccount(client, "5.00");
        Long to = newAccount(client, "0.00");

        assertThatThrownBy(() -> transferService.transfer(new TransferRequest(from, to, new BigDecimal("10.00"))))
                .isInstanceOf(InsufficientFundsException.class);

        assertThat(balanceOf(from)).isEqualByComparingTo("5.00");
        assertThat(balanceOf(to)).isEqualByComparingTo("0.00");
        // want this to be zero because a rollback shouldn't write a transfer
        assertThat(rowsIn("transfers")).as("transfer rows").isZero();
    }
}
