package com.example.transfer_demo.accounts;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

import com.example.transfer_demo.clients.Client;
import com.example.transfer_demo.clients.ClientService;
import com.example.transfer_demo.common.TxProbe;
import com.example.transfer_demo.common.exceptions.NotFoundException;

@Service
public class AccountService {
    private final AccountRepository repo;
    private final ClientService clientService;

    public AccountService(AccountRepository repo, ClientService clientService) {
        this.repo = repo;
        this.clientService = clientService;
    }

    public Account open(Long clientId, BigDecimal openingBalance) {
        Client client = clientService.get(clientId);
        return repo.save(new Account(client, openingBalance));
    }

    public Account get(Long id) {

        return repo.findById(id).orElseThrow(() -> new NotFoundException("Account", id));
    }

    public Account freeze(Long id) {
        Account account = get(id);
        account.freeze();
        return repo.save(account);
    }

    public Account unfreeze(Long id) {
        Account account = get(id);
        account.unfreeze();
        return repo.save(account);
    }

}
