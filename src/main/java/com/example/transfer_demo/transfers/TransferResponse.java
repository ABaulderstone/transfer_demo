package com.example.transfer_demo.transfers;

import java.math.BigDecimal;
import java.time.Instant;

public record TransferResponse(Long id, Long fromAccountId, Long toAccountId, BigDecimal amount,
        TransferStatus status, Instant createdAt, Instant completedAt) {

    public static TransferResponse from(Transfer t) {
        return new TransferResponse(t.getId(), t.getFrom().getId(), t.getTo().getId(), t.getAmount(),
                t.getStatus(), t.getCreatedAt(), t.getCompletedAt());
    }
}