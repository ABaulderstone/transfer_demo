package com.example.transfer_demo.statements;

import org.springframework.context.ApplicationEventPublisher;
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
    private final ApplicationEventPublisher events;

    public StatementService(AccountService accountService, StatementRepository statements,
            ApplicationEventPublisher events) {
        this.accountService = accountService;
        this.statements = statements;
        this.events = events;

    }

    /** Saves a PENDING statement and hands the slow part to a background thread. */
    @Transactional
    public Statement request(Long accountId) {
        TxProbe.log("StatementService.request");
        Account account = accountService.get(accountId);
        Statement statement = statements.save(Statement.pending(account));
        // don't generate yet - wait until this transaction has been comitted to get to
        // work.
        events.publishEvent(new StatementRequested(statement.getId()));
        return statement;
    }

    public List<Statement> forAccount(Long accountId) {
        return statements.findByAccountIdOrderByIdAsc(accountId);
    }
}
