package com.example.transfer_demo.transfers;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.transfer_demo.accounts.Account;

import com.example.transfer_demo.accounts.AccountRepository;
import com.example.transfer_demo.accounts.AccountService;
import com.example.transfer_demo.accounts.InsufficientFundsException;
import com.example.transfer_demo.audit.AuditService;
import com.example.transfer_demo.common.TxProbe;
import com.example.transfer_demo.common.exceptions.NotFoundException;
import com.example.transfer_demo.notifications.NotificationService;

@Service
public class TransferService {

    private final AccountService accountService;
    private final AccountRepository accounts;
    private final TransferRepository transfers;
    private final AuditService audit;
    private final ApplicationEventPublisher events;

    public TransferService(AccountService accountService, AccountRepository accounts, TransferRepository transfers,
            AuditService audit, ApplicationEventPublisher events) {
        this.accountService = accountService;
        this.accounts = accounts;
        this.transfers = transfers;
        this.audit = audit;
        this.events = events;

    }

    /**
     * Moves money between two accounts, all or nothing.
     * Failures leave this method as exceptions, so the transaction rolls back.
     * Don't catch them in here: a caught exception means a commit
     * 
     * @throws InsufficientFundsException
     */
    @Transactional(rollbackFor = InsufficientFundsException.class) // rollback on checked exception
    public Transfer transfer(TransferRequest request) throws InsufficientFundsException {
        TxProbe.log("TransferService.transfer");

        try {
            Transfer transfer = moveMoney(request);
            audit.recordSuccess(request.fromAccountId(), request.toAccountId(), request.amount(),
                    "Transfer " + transfer.getId());
            // publish event here but the listener will only run if the transaction commits
            events.publishEvent(new TransferCompleted(transfer.getId(), transfer.getFrom().getClient().getEmail(),
                    transfer.getAmount()));
            return transfer;
        } catch (InsufficientFundsException | RuntimeException e) {
            audit.recordFailure(request.fromAccountId(), request.toAccountId(), request.amount(),
                    e.getMessage());
            throw e;
        }
    }

    public Transfer get(Long id) {
        return transfers.findById(id).orElseThrow(() -> new NotFoundException("Transfer", id));
    }

    // A plain private helper. No annotation: it runs inside transfer()'s
    // transaction
    // because it's called from inside it, on the same thread.
    private Transfer moveMoney(TransferRequest request) throws InsufficientFundsException {
        Account from = accountService.get(request.fromAccountId());
        Account to = accountService.get(request.toAccountId());

        Transfer transfer = transfers.save(Transfer.pending(from, to, request.amount()));

        from.debit(request.amount());
        accounts.save(from);

        to.credit(request.amount()); // throws if the destination is frozen
        accounts.save(to);

        transfer.complete();
        return transfers.save(transfer);
    }
}