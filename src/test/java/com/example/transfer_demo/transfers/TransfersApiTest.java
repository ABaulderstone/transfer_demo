package com.example.transfer_demo.transfers;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import com.example.transfer_demo.support.IntegrationTest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// All Api level tests are passing, the shape can be correct and the behavior still wrong
class TransfersApiTest extends IntegrationTest {

    @Test
    void transfersAndReadsBack() throws Exception {
        Long client = newClient("Joe Citizen");
        Long from = newAccount(client, "100.00");
        Long to = newAccount(client, "0.00");

        mvc.perform(post("/api/transfers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"fromAccountId": %d, "toAccountId": %d, "amount": 25.50}
                        """.formatted(from, to)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        mvc.perform(get("/api/transfers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(25.50));
    }

    @Test
    void aFrozenDestinationIsA422() throws Exception {
        Long client = newClient("Joe Citizen");
        Long from = newAccount(client, "100.00");
        Long to = newAccount(client, "0.00");
        accountService.freeze(to);

        mvc.perform(post("/api/transfers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"fromAccountId": %d, "toAccountId": %d, "amount": 10}
                        """.formatted(from, to)))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.title").value("Transfer Rejected"))
                .andExpect(jsonPath("$.detail").value("Account " + to + " is frozen"));
    }

    @Test
    void notEnoughMoneyIsA422() throws Exception {
        Long client = newClient("Joe Citizen");
        Long from = newAccount(client, "5.00");
        Long to = newAccount(client, "0.00");

        mvc.perform(post("/api/transfers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"fromAccountId": %d, "toAccountId": %d, "amount": 10}
                        """.formatted(from, to)))
                .andExpect(status().isUnprocessableContent());
    }
}