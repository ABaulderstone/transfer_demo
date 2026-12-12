package com.example.transfer_demo.audit;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class AuditController {

    private final AuditService auditService;

    public AuditController(AuditService auditService) {
        this.auditService = auditService;
    }

    @GetMapping("/api/audit")
    List<AuditEntryResponse> forAccount(@RequestParam Long accountId) {
        return auditService.forAccount(accountId).stream().map(AuditEntryResponse::from).toList();
    }
}