package com.example.transfer_demo.statements;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class StatementController {

    private final StatementService statementService;

    public StatementController(StatementService statementService) {
        this.statementService = statementService;
    }

    // 202 Accepted: the statement exists, but it's still being generated.
    @PostMapping("/api/accounts/{accountId}/statements")
    ResponseEntity<StatementResponse> request(@PathVariable Long accountId) {
        return ResponseEntity.accepted().body(StatementResponse.from(statementService.request(accountId)));
    }

    @GetMapping("/api/accounts/{accountId}/statements")
    List<StatementResponse> forAccount(@PathVariable Long accountId) {
        return statementService.forAccount(accountId).stream().map(StatementResponse::from).toList();
    }
}
