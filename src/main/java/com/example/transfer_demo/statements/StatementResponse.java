package com.example.transfer_demo.statements;

import java.math.BigDecimal;
import java.time.Instant;

public record StatementResponse(Long id, Long accountId, StatementStatus status, String addressedTo,
        Integer transferCount, BigDecimal totalIn, BigDecimal totalOut,
        Instant createdAt, Instant completedAt) {

    public static StatementResponse from(Statement s) {
        return new StatementResponse(s.getId(), s.getAccount().getId(), s.getStatus(), s.getAddressedTo(),
                s.getTransferCount(), s.getTotalIn(), s.getTotalOut(), s.getCreatedAt(), s.getCompletedAt());
    }
}
