package com.example.transfer_demo.statements;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "statement_lines")
public class StatementLine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "statement_id")
    private Statement statement;

    @Column(nullable = false)
    private Long transferId;

    /** Positive for money in, negative for money out. */
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    protected StatementLine() {

    }

    public StatementLine(Statement statement, Long transferId, BigDecimal amount) {
        this.statement = statement;
        this.transferId = transferId;
        this.amount = amount;
    }

    public BigDecimal getAmount() {
        return amount;
    }
}