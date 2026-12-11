package com.example.transfer_demo.accounts;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RequestMapping("/api")
@RestController
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping("/clients/{clientId}/accounts")
    ResponseEntity<AccountResponse> open(@PathVariable Long clientId,
            @Valid @RequestBody OpenAccountRequest request) {
        Account account = accountService.open(clientId, request.openingBalance());
        return ResponseEntity.created(URI.create("/api/accounts/" + account.getId()))
                .body(AccountResponse.from(account));
    }

    @GetMapping("/accounts/{id}")
    AccountResponse get(@PathVariable Long id) {
        return AccountResponse.from(accountService.get(id));
    }

    @PostMapping("/accounts/{id}/freeze")
    AccountResponse freeze(@PathVariable Long id) {
        return AccountResponse.from(accountService.freeze(id));
    }

    @PostMapping("/accounts/{id}/unfreeze")
    AccountResponse unfreeze(@PathVariable Long id) {
        return AccountResponse.from(accountService.unfreeze(id));
    }
}
