package com.example.transfer_demo.fees;

import java.util.ArrayList;
import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import com.example.transfer_demo.accounts.Account;
import com.example.transfer_demo.accounts.AccountRepository;
import com.example.transfer_demo.accounts.InsufficientFundsException;
import com.example.transfer_demo.common.TxProbe;
import com.example.transfer_demo.transfers.Transfer;
import com.example.transfer_demo.transfers.TransferRequest;
import com.example.transfer_demo.transfers.TransferService;

// FeeRun holds state so instantiate with new rather than use a Singleton
public class FeeRun {

    private final TransferService transferService;
    private final AccountRepository accounts;
    private final Long clientId;
    private final FeeRunRequest request;
    private final List<Long> transferIds = new ArrayList<>();

    public FeeRun(TransferService transferService, AccountRepository accounts,
            Long clientId, FeeRunRequest request) {
        this.transferService = transferService;
        this.accounts = accounts;
        this.clientId = clientId;
        this.request = request;
    }

    // BROKEN ON PURPOSE: this object isn't a Spring bean, so nothing reads this
    // annotation.
    @Transactional(rollbackFor = InsufficientFundsException.class)
    public List<Long> run() throws InsufficientFundsException {
        TxProbe.log("FeeRun.run");
        for (Account account : accounts.findByClientIdOrderByIdAsc(clientId)) {
            Transfer fee = transferService.transfer(
                    new TransferRequest(account.getId(), request.feeAccountId(), request.amountPerAccount()));
            transferIds.add(fee.getId());
        }
        return List.copyOf(transferIds);
    }
}