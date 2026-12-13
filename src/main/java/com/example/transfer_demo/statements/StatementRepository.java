package com.example.transfer_demo.statements;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface StatementRepository extends JpaRepository<Statement, Long> {
    List<Statement> findByAccountIdOrderByIdAsc(Long accountId);
}
