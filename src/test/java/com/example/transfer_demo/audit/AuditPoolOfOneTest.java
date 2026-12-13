package com.example.transfer_demo.audit;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.CannotCreateTransactionException;

import com.example.transfer_demo.support.IntegrationTest;
import com.example.transfer_demo.transfers.TransferRequest;
import com.example.transfer_demo.transfers.TransferService;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// REQUIRES_NEW uses a second connection - this will fail. 
@TestPropertySource(properties = {
        "spring.datasource.hikari.maximum-pool-size=1",
        "spring.datasource.hikari.connection-timeout=250" // the minimum: fail fast
})
class AuditPoolOfOneTest extends IntegrationTest {

    @Autowired
    TransferService transferService;

    @Test
    void requiresNewStarvesAPoolOfOne() {
        Long client = newClient("Joe Citizen");
        Long from = newAccount(client, "100.00");
        Long to = newAccount(client, "0.00");
        accountService.freeze(to);

        assertThatThrownBy(() -> transferService.transfer(new TransferRequest(from, to, new BigDecimal("30.00"))))
                .isInstanceOf(CannotCreateTransactionException.class)
                .rootCause()
                .hasMessageContaining("Connection is not available, request timed out after");

        // Worse than an error: the audit row we wanted is missing, and the original
        // AccountFrozenException was replaced by a connection-pool error.
        assertThat(rowsIn("audit_log")).isZero();
        assertThat(balanceOf(from)).isEqualByComparingTo("100.00");
    }
}