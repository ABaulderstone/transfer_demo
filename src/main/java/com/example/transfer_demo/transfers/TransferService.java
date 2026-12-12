package com.example.transfer_demo.transfers;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.transfer_demo.accounts.Account;
import com.example.transfer_demo.accounts.AccountFrozenException;
import com.example.transfer_demo.accounts.AccountRepository;
import com.example.transfer_demo.accounts.AccountService;
import com.example.transfer_demo.accounts.InsufficientFundsException;
import com.example.transfer_demo.common.TxProbe;
import com.example.transfer_demo.common.exceptions.NotFoundException;

@Service
public class TransferService {

    private final AccountService accountService;
    private final AccountRepository accounts;
    private final TransferRepository transfers;

    public TransferService(AccountService accountService, AccountRepository accounts,
            TransferRepository transfers) {
        this.accountService = accountService;
        this.accounts = accounts;
        this.transfers = transfers;
    }

    @Transactional(rollbackFor = InsufficientFundsException.class) // rollback on checked exception
    public Transfer transfer(TransferRequest request) {
        TxProbe.log("TransferService.transfer");

        Account from = accountService.get(request.fromAccountId());
        Account to = accountService.get(request.toAccountId());

        Transfer transfer = transfers.save(Transfer.pending(from, to, request.amount()));
        // broken - catches the failure to record the failed transaction but doesn't
        // rethrow - transactions not rolled back
        try {
            from.debit(request.amount());
            accounts.save(from);

            to.credit(request.amount()); // throws if the destination is frozen
            accounts.save(to);

            transfer.complete();
        } catch (InsufficientFundsException | AccountFrozenException e) {
            transfer.fail(e.getMessage());
        }
        return transfers.save(transfer);
    }

    // Left the broken code for posterity
    // public List<BatchItemResult> transferAll(List<TransferRequest> requests) {
    // TxProbe.log("TransferService.transferAll");
    // List<BatchItemResult> results = new ArrayList<>();
    // for (TransferRequest request : requests) {
    // try {
    // Transfer transfer = transfer(request); // this.transfer refers to the actual
    // service, bypasses proxy
    // results.add(BatchItemResult.completed(transfer.getId()));
    // } catch (InsufficientFundsException | RuntimeException e) {
    // results.add(BatchItemResult.failed(e.getMessage()));
    // }
    // }
    // return results;
    // }

    public Transfer get(Long id) {
        return transfers.findById(id).orElseThrow(() -> new NotFoundException("Transfer", id));
    }
}