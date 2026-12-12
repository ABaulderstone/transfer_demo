package com.example.transfer_demo.audit;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.example.transfer_demo.accounts.AccountFrozenException;
import com.example.transfer_demo.support.IntegrationTest;
import com.example.transfer_demo.transfers.TransferRequest;
import com.example.transfer_demo.transfers.TransferService;

import java.math.BigDecimal;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

class AuditTest extends IntegrationTest {

    @Autowired
    TransferService transferService;

    @Test
    void aSuccessfulTransferIsAudited() throws Exception {
        Long client = newClient("Joe Citizen");
        Long from = newAccount(client, "100.00");
        Long to = newAccount(client, "0.00");

        transferService.transfer(new TransferRequest(from, to, new BigDecimal("30.00")));

        mvc.perform(get("/api/audit").param("accountId", from.toString()))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].outcome").value("SUCCEEDED"))
                .andExpect(jsonPath("$[0].detail").value("Transfer 1"));
    }

    @Test
    void aFailedTransferIsAuditedEvenThoughItRolledBack() {
        Long client = newClient("Joe Citizen");
        Long from = newAccount(client, "100.00");
        Long to = newAccount(client, "0.00");
        accountService.freeze(to);

        assertThatThrownBy(() -> transferService.transfer(new TransferRequest(from, to, new BigDecimal("30.00"))))
                .isInstanceOf(AccountFrozenException.class);

        // The transfer rolled back...
        assertThat(balanceOf(from)).isEqualByComparingTo("100.00");
        assertThat(rowsIn("transfers")).isZero();
        // ...but the record of the attempt survived.
        assertThat(jdbc.queryForList("SELECT outcome, detail FROM audit_log"))
                .as("audit rows")
                .containsExactly(Map.of("outcome", "FAILED", "detail", "Account " + to + " is frozen"));
    }
}