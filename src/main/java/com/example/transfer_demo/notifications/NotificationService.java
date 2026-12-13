package com.example.transfer_demo.notifications;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class NotificationService {

    private final FakeEmailSender emailSender;

    public NotificationService(FakeEmailSender emailSender) {
        this.emailSender = emailSender;
    }

    public void transferCompleted(String clientEmail, Long transferId, BigDecimal amount) {
        emailSender.send(new Email(clientEmail, "Transfer " + transferId + " of $" + amount + " completed"));
    }
}