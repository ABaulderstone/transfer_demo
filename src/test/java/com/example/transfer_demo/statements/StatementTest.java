package com.example.transfer_demo.statements;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.example.transfer_demo.support.IntegrationTest;
import com.example.transfer_demo.transfers.TransferRequest;
import com.example.transfer_demo.transfers.TransferService;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class StatementTest extends IntegrationTest {

    @Autowired
    TransferService transferService;

    @Test
    void generatesAStatementInTheBackground() throws Exception {
        Long client = newClient("Joe Citizen");
        Long account = newAccount(client, "100.00");
        Long other = newAccount(client, "0.00");
        transferService.transfer(new TransferRequest(account, other, new BigDecimal("30.00")));
        transferService.transfer(new TransferRequest(other, account, new BigDecimal("5.00")));

        mvc.perform(post("/api/accounts/{id}/statements", account))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.status").value("PENDING"));

        // The work happens on another thread, so poll until it's done (or give up).
        await().atMost(Duration.ofSeconds(5))
                .untilAsserted(() -> assertThat(jdbc.queryForObject("SELECT status FROM statements", String.class))
                        .isEqualTo("COMPLETED"));

        assertThat(jdbc.queryForMap("SELECT addressed_to, transfer_count FROM statements"))
                .isEqualTo(Map.of("addressed_to", "Joe Citizen", "transfer_count", 2));
        assertThat(rowsIn("statement_lines")).isEqualTo(2);

        mvc.perform(get("/api/accounts/{id}/statements", account))
                .andExpect(jsonPath("$[0].totalIn").value(5.00))
                .andExpect(jsonPath("$[0].totalOut").value(30.00));
    }
}