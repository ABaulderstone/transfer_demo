package com.example.transfer_demo.transfers;

import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.example.transfer_demo.accounts.AccountFrozenException;
import com.example.transfer_demo.accounts.InsufficientFundsException;
import com.example.transfer_demo.clients.Client;
import com.example.transfer_demo.support.IntegrationTest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class TransferAtomicityTest extends IntegrationTest {

    @Autowired
    TransferService transferService;

    @Test
    void aTransferMovesMoney() throws Exception {
        Long client = newClient("Joe Citizen");
        Long from = newAccount(client, "100.00");
        Long to = newAccount(client, "0.00");

        transferService.transfer(new TransferRequest(from, to, new BigDecimal("30.00")));
        assertThat(balanceOf(from)).isEqualByComparingTo("70.00");
        assertThat(balanceOf(to)).isEqualByComparingTo("30.00");
    }

    @Test
    void aFailedTransferChangesNothing() throws Exception {
        Long client = newClient("Joe Citizen");
        Long from = newAccount(client, "100.00");
        Long to = newAccount(client, "0.00");
        accountService.freeze(to); // frozen account can't receive money and should cause an error

        assertThatThrownBy(() -> transferService.transfer(new TransferRequest(from, to, new BigDecimal("30.00"))))
                .isInstanceOf(AccountFrozenException.class);

        assertThat(balanceOf(from)).as("source balance").isEqualByComparingTo("100.00"); // error HERE
        assertThat(balanceOf(to)).as("destination balance").isEqualByComparingTo("0.00");
        assertThat(rowsIn("transfers")).as("transfer rows").isZero();

    }
}
