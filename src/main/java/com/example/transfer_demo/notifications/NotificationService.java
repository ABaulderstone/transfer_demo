package com.example.transfer_demo.notifications;

import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.example.transfer_demo.transfers.TransferCompleted;

@Service
public class NotificationService {

    private final FakeEmailSender emailSender;

    public NotificationService(FakeEmailSender emailSender) {
        this.emailSender = emailSender;
    }

    // only send after the transaction that publishes the event commits
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void on(TransferCompleted event) {
        emailSender.send(new Email(event.clientEmail(),
                "Transfer " + event.transferId() + " of $" + event.amount() + " completed"));
    }
}