package com.example.transfer_demo.transfers;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import com.example.transfer_demo.support.IntegrationTest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class BatchTransferTest extends IntegrationTest {

    @Test
    void eachTransferInABatchIsAllOrNothing() throws Exception {
        Long client = newClient("Joe Citizen");
        Long a = newAccount(client, "100.00");
        Long b = newAccount(client, "0.00");
        Long frozen = newAccount(client, "0.00");
        accountService.freeze(frozen);

        mvc.perform(post("/api/transfers/batch")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"transfers": [
                          {"fromAccountId": %1$d, "toAccountId": %2$d, "amount": 10},
                          {"fromAccountId": %1$d, "toAccountId": %3$d, "amount": 20},
                          {"fromAccountId": %1$d, "toAccountId": %2$d, "amount": 5}
                        ]}
                        """.formatted(a, b, frozen)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].error").doesNotExist())
                .andExpect(jsonPath("$[1].error").value("Account " + frozen + " is frozen"))
                .andExpect(jsonPath("$[2].error").doesNotExist());

        // Only the 10 and the 5 should have left account A. The 20 must not.
        assertThat(balanceOf(a)).as("balance of A").isEqualByComparingTo("85.00");
        assertThat(balanceOf(b)).as("balance of B").isEqualByComparingTo("15.00");
        assertThat(balanceOf(frozen)).as("balance of the frozen account").isEqualByComparingTo("0.00");
        assertThat(rowsIn("transfers")).as("transfer rows").isEqualTo(2);
    }
}