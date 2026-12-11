package com.example.transfer_demo;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import com.example.transfer_demo.support.IntegrationTest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ClientsAndAccountsApiTest extends IntegrationTest {

        @Test
        void createsAClientAndOpensAnAccount() throws Exception {
                mvc.perform(post("/api/clients")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                {"name": "Joe Citizen", "email": "joe@example.com"}
                                                """))
                                .andExpect(status().isCreated())
                                .andExpect(header().string("Location", "/api/clients/1"))
                                .andExpect(jsonPath("$.name").value("Joe Citizen"));

                mvc.perform(post("/api/clients/1/accounts")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                {"openingBalance": 1000.00}
                                                """))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.clientId").value(1))
                                .andExpect(jsonPath("$.balance").value(1000.00))
                                .andExpect(jsonPath("$.status").value("ACTIVE"));
        }

        @Test
        void freezesAndUnfreezesAnAccount() throws Exception {
                Long accountId = newAccount(newClient("Joe Citizen"), "100.00");

                mvc.perform(post("/api/accounts/{id}/freeze", accountId))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.status").value("FROZEN"));

                mvc.perform(post("/api/accounts/{id}/unfreeze", accountId))
                                .andExpect(jsonPath("$.status").value("ACTIVE"));
        }

        @Test
        void unknownAccountIsAProblemDetail404() throws Exception {
                mvc.perform(get("/api/accounts/999"))
                                .andExpect(status().isNotFound())
                                .andExpect(header().string("Content-Type", "application/problem+json"))
                                .andExpect(jsonPath("$.detail").value("Account 999 not found"));
        }

        @Test
        void rejectsANegativeOpeningBalance() throws Exception {
                Long clientId = newClient("Joe Citizen");

                mvc.perform(post("/api/clients/{id}/accounts", clientId)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                {"openingBalance": -5}
                                                """))
                                .andExpect(status().isBadRequest());
        }
}