package com.example.transfer_demo.accounts;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account, Long> {
    List<Account> findByClientIdOrderByIdAsc(Long clientId);

}
