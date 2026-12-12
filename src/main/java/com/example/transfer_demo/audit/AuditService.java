package com.example.transfer_demo.audit;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.transfer_demo.common.TxProbe;

@Service
public class AuditService {
    private final AuditRepository repo;

    public AuditService(AuditRepository repo) {
        this.repo = repo;
    }

    // deliberately broken - plain @Transactional joins the caller transaction -
    // failed row rolls back (Will never record FAILED outcomes)
    @Transactional
    public void record(Long fromAccountId, Long toAccountId, BigDecimal amount, AuditOutcome outcome, String detail) {
        TxProbe.log("AuditService.record(" + outcome + ")");
        repo.save(new AuditEntry(fromAccountId, toAccountId, amount, outcome, detail));
    }

    public List<AuditEntry> forAccount(Long accountId) {
        return repo.findByFromAccountIdOrToAccountIdOrderByIdAsc(accountId, accountId);
    }

}
