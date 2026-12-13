package com.example.transfer_demo.transfers;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface TransferRepository extends JpaRepository<Transfer, Long> {

    @Query("""
                SELECT t FROM Transfer t
                WHERE (t.from.id = :accountId OR t.to.id = :accountId) AND t.status = 'COMPLETED'
                ORDER BY t.id
            """)
    List<Transfer> findCompletedForAccount(Long accountId);
}
