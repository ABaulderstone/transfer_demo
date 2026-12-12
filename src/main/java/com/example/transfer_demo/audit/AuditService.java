package com.example.transfer_demo.audit;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.example.transfer_demo.common.TxProbe;

@Service
public class AuditService {
    private final AuditRepository repo;

    public AuditService(AuditRepository repo) {
        this.repo = repo;
    }

    // this should roll back if the caller does - it means the transfer didn't fail
    // it simply didn't happen.
    @Transactional
    public void recordSuccess(Long fromAccountId, Long toAccountId, BigDecimal amount, String detail) {
        TxProbe.log("AuditService.recordSuccess");
        repo.save(new AuditEntry(fromAccountId, toAccountId, amount, AuditOutcome.SUCCEEDED, detail));
    }

    /**
     * Runs in its own, separate transaction (REQUIRES_NEW): the caller's
     * transaction is
     * suspended, this one commits on its own connection, then the caller resumes.
     * So the row survives when the caller rolls back.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordFailure(Long fromAccountId, Long toAccountId, BigDecimal amount, String detail) {
        TxProbe.log("AuditService.recordFailure");
        repo.save(new AuditEntry(fromAccountId, toAccountId, amount, AuditOutcome.FAILED, detail));
    }

    public List<AuditEntry> forAccount(Long accountId) {
        return repo.findByFromAccountIdOrToAccountIdOrderByIdAsc(accountId, accountId);
    }

}
