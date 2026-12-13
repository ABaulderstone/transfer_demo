package com.example.transfer_demo.notifications;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.example.transfer_demo.common.TxProbe;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

// Stand in for an actual email client. Either way the point is the same, once you call send() you've lost control of the email - a transaction can't unsend it
// Well maybe some email services do offer that now but mostly not a thing..
@Component
public class FakeEmailSender {

    private static final Logger log = LoggerFactory.getLogger(FakeEmailSender.class);

    private final List<Email> sent = new CopyOnWriteArrayList<>();

    public void send(Email email) {
        TxProbe.log("FakeEmailSender.send");
        log.info("Notification sent: {}", email);
        sent.add(email);
    }

    public List<Email> sent() {
        return List.copyOf(sent);
    }

    public void clear() {
        sent.clear();
    }
}
