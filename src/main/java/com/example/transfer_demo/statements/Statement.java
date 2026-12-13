package com.example.transfer_demo.statements;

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

import java.math.BigDecimal;
import java.time.Instant;

import com.example.transfer_demo.accounts.Account;

@Entity
@Table(name = "statements")
public class Statement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id")
    private Account account;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatementStatus status;

    private String addressedTo;

    private Integer transferCount;

    @Column(precision = 19, scale = 2)
    private BigDecimal totalIn;

    @Column(precision = 19, scale = 2)
    private BigDecimal totalOut;

    @Column(nullable = false)
    private Instant createdAt;

    private Instant completedAt;

    protected Statement() {

    }

    public static Statement pending(Account account) {
        Statement statement = new Statement();
        statement.account = account;
        statement.status = StatementStatus.PENDING;
        statement.createdAt = Instant.now();
        return statement;
    }

    public void complete(String addressedTo, int transferCount, BigDecimal totalIn, BigDecimal totalOut) {
        this.addressedTo = addressedTo;
        this.transferCount = transferCount;
        this.totalIn = totalIn;
        this.totalOut = totalOut;
        this.status = StatementStatus.COMPLETED;
        this.completedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Account getAccount() {
        return account;
    }

    public StatementStatus getStatus() {
        return status;
    }

    public String getAddressedTo() {
        return addressedTo;
    }

    public Integer getTransferCount() {
        return transferCount;
    }

    public BigDecimal getTotalIn() {
        return totalIn;
    }

    public BigDecimal getTotalOut() {
        return totalOut;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }
}
