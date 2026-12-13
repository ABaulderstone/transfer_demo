package com.example.transfer_demo.fees;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.transfer_demo.accounts.AccountRepository;
import com.example.transfer_demo.accounts.InsufficientFundsException;
import com.example.transfer_demo.clients.ClientService;
import com.example.transfer_demo.transfers.TransferService;

@Service
public class FeeService {

    private final ClientService clientService;
    private final TransferService transferService;
    private final AccountRepository accounts;

    public FeeService(ClientService clientService, TransferService transferService,
            AccountRepository accounts) {
        this.clientService = clientService;
        this.transferService = transferService;
        this.accounts = accounts;
    }

    // Each transfer inside .run joins this transaction.
    @Transactional(rollbackFor = InsufficientFundsException.class)
    public List<Long> chargeClient(Long clientId, FeeRunRequest request) throws InsufficientFundsException {
        clientService.get(clientId); // 404 if the client doesn't exist
        return new FeeRun(transferService, accounts, clientId, request).run();
    }
}