package com.example.transfer_demo.audit;

import java.math.BigDecimal;
import java.time.Instant;

public record AuditEntryResponse(Long id, Long fromAccountId, Long toAccountId, BigDecimal amount,
        AuditOutcome outcome, String detail, Instant createdAt) {

    public static AuditEntryResponse from(AuditEntry e) {
        return new AuditEntryResponse(e.getId(), e.getFromAccountId(), e.getToAccountId(), e.getAmount(),
                e.getOutcome(), e.getDetail(), e.getCreatedAt());
    }
}