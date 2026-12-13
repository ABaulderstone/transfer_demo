package com.example.transfer_demo.notifications;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.example.transfer_demo.accounts.AccountFrozenException;
import com.example.transfer_demo.fees.FeeRunRequest;
import com.example.transfer_demo.fees.FeeService;
import com.example.transfer_demo.support.IntegrationTest;
import com.example.transfer_demo.transfers.TransferRequest;
import com.example.transfer_demo.transfers.TransferService;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class NotificationTest extends IntegrationTest {

    @Autowired
    TransferService transferService;

    @Autowired
    FeeService feeService;

    @Autowired
    FakeEmailSender emailSender;

    @BeforeEach
    void clearSentEmails() {
        emailSender.clear();
    }

    @Test
    void aCompletedTransferSendsAnEmail() throws Exception {
        Long client = newClient("Ada Lovelace");
        Long from = newAccount(client, "100.00");
        Long to = newAccount(client, "0.00");

        transferService.transfer(new TransferRequest(from, to, new BigDecimal("30.00")));

        assertThat(emailSender.sent())
                .containsExactly(new Email("ada.lovelace@example.com", "Transfer 1 of $30.00 completed"));
    }

    @Test
    void noEmailForAFeeRunThatRolledBack() {
        Long feeAccount = newAccount(newClient("Adviser Practice"), "0.00");
        Long client = newClient("Ada Lovelace");
        newAccount(client, "100.00");
        Long second = newAccount(client, "50.00");
        accountService.freeze(second); // the first fee succeeds, the second fails, the run rolls back

        assertThatThrownBy(
                () -> feeService.chargeClient(client, new FeeRunRequest(feeAccount, new BigDecimal("10.00"))))
                .isInstanceOf(AccountFrozenException.class);

        assertThat(emailSender.sent()).as("emails sent").isEmpty();
    }
}