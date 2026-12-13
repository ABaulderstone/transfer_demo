package com.example.transfer_demo.statements;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import com.example.transfer_demo.common.TxProbe;
import com.example.transfer_demo.common.exceptions.NotFoundException;
import com.example.transfer_demo.transfers.Transfer;
import com.example.transfer_demo.transfers.TransferRepository;

import java.math.BigDecimal;
import java.util.List;

@Component
public class StatementGenerator {

    private final StatementRepository statements;
    private final StatementLineRepository lines;
    private final TransferRepository transfers;

    public StatementGenerator(StatementRepository statements, StatementLineRepository lines,
            TransferRepository transfers) {
        this.statements = statements;
        this.lines = lines;
        this.transfers = transfers;
    }

    // BROKEN ON PURPOSE: runs on another thread, where the caller's transaction
    // doesn't exist.
    @Async
    public void generate(Long statementId) {
        TxProbe.log("StatementGenerator.generate");

        Statement statement = statements.findById(statementId)
                .orElseThrow(() -> new NotFoundException("Statement", statementId));
        Long accountId = statement.getAccount().getId();

        BigDecimal totalIn = BigDecimal.ZERO;
        BigDecimal totalOut = BigDecimal.ZERO;
        List<Transfer> forAccount = transfers.findCompletedForAccount(accountId);
        for (Transfer transfer : forAccount) {
            boolean moneyIn = transfer.getTo().getId().equals(accountId);
            BigDecimal signed = moneyIn ? transfer.getAmount() : transfer.getAmount().negate();
            lines.save(new StatementLine(statement, transfer.getId(), signed));
            if (moneyIn) {
                totalIn = totalIn.add(transfer.getAmount());
            } else {
                totalOut = totalOut.add(transfer.getAmount());
            }
        }

        String addressedTo = statement.getAccount().getClient().getName();
        statement.complete(addressedTo, forAccount.size(), totalIn, totalOut);
        statements.save(statement);
    }
}