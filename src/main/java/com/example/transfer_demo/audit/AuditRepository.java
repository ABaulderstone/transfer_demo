package com.example.transfer_demo.audit;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditRepository extends JpaRepository<AuditEntry, Long> {

    List<AuditEntry> findByFromAccountIdOrToAccountIdOrderByIdAsc(Long fromAccountId, Long toAccountId);

}
