package com.example.transfer_demo.statements;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.transfer_demo.accounts.Account;
import com.example.transfer_demo.accounts.AccountService;
import com.example.transfer_demo.common.TxProbe;

import java.util.List;

@Service
public class StatementService {

    private final AccountService accountService;
    private final StatementRepository statements;
    private final StatementGenerator generator;

    public StatementService(AccountService accountService, StatementRepository statements,
            StatementGenerator generator) {
        this.accountService = accountService;
        this.statements = statements;
        this.generator = generator;
    }

    /** Saves a PENDING statement and hands the slow part to a background thread. */
    @Transactional
    public Statement request(Long accountId) {
        TxProbe.log("StatementService.request");
        Account account = accountService.get(accountId);
        Statement statement = statements.save(Statement.pending(account));
        generator.generate(statement.getId()); // BROKEN ON PURPOSE: returns at once, work happens elsewhere
        return statement;
    }

    public List<Statement> forAccount(Long accountId) {
        return statements.findByAccountIdOrderByIdAsc(accountId);
    }
}
