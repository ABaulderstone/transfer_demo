package com.example.transfer_demo.fees;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import com.example.transfer_demo.support.IntegrationTest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class FeeRunTest extends IntegrationTest {

    @Test
    void chargesEveryAccountOfTheClient() throws Exception {
        Long adviser = newClient("Adviser Practice");
        Long feeAccount = newAccount(adviser, "0.00");
        Long client = newClient("Joe Citizen");
        Long first = newAccount(client, "100.00");
        Long second = newAccount(client, "50.00");

        mvc.perform(post("/api/clients/{id}/fee-run", client)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"feeAccountId": %d, "amountPerAccount": 10}
                        """.formatted(feeAccount)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transferIds.length()").value(2));

        assertThat(balanceOf(first)).isEqualByComparingTo("90.00");
        assertThat(balanceOf(second)).isEqualByComparingTo("40.00");
        assertThat(balanceOf(feeAccount)).isEqualByComparingTo("20.00");
    }

    @Test
    void aFeeRunIsAllOrNothing() throws Exception {
        Long adviser = newClient("Adviser Practice");
        Long feeAccount = newAccount(adviser, "0.00");
        Long client = newClient("Joe Citizen");
        Long first = newAccount(client, "100.00");
        Long second = newAccount(client, "50.00");
        accountService.freeze(second); // the second fee will fail, after the first succeeded

        mvc.perform(post("/api/clients/{id}/fee-run", client)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"feeAccountId": %d, "amountPerAccount": 10}
                        """.formatted(feeAccount)))
                .andExpect(status().isUnprocessableContent());

        assertThat(balanceOf(first)).as("first account").isEqualByComparingTo("100.00");
        assertThat(balanceOf(feeAccount)).as("fee account").isEqualByComparingTo("0.00");
        assertThat(rowsIn("transfers")).as("transfer rows").isZero();
        // The SUCCEEDED audit row for the first fee rolled back with the run (it joined
        // the transaction). Only the FAILED row, written with REQUIRES_NEW, is left.
        assertThat(jdbc.queryForList("SELECT outcome FROM audit_log ORDER BY id", String.class))
                .as("audit outcomes")
                .containsExactly("FAILED");
    }
}
