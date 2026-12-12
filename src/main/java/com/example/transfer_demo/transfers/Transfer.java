package com.example.transfer_demo.transfers;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

import java.math.BigDecimal;
import java.time.Instant;

import com.example.transfer_demo.accounts.Account;

@Entity
@Table(name = "transfers")
public class Transfer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "from_account_id")
    private Account from;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "to_account_id")
    private Account to;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransferStatus status;

    @Column(nullable = false)
    private Instant createdAt;

    private Instant completedAt;

    @Transient
    private String failureReason;

    protected Transfer() {
        // for JPA
    }

    public static Transfer pending(Account from, Account to, BigDecimal amount) {
        Transfer transfer = new Transfer();
        transfer.from = from;
        transfer.to = to;
        transfer.amount = amount;
        transfer.status = TransferStatus.PENDING;
        transfer.createdAt = Instant.now();
        return transfer;
    }

    public void complete() {
        status = TransferStatus.COMPLETED;
        completedAt = Instant.now();
    }

    public void fail(String reason) {
        status = TransferStatus.FAILED;
        failureReason = reason;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public Long getId() {
        return id;
    }

    public Account getFrom() {
        return from;
    }

    public Account getTo() {
        return to;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public TransferStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }
}