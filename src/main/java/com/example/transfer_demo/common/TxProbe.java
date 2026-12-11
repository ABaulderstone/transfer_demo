package com.example.transfer_demo.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.support.TransactionSynchronizationManager;

public class TxProbe {
    private static final Logger log = LoggerFactory.getLogger(TxProbe.class);

    private TxProbe() {
    }

    public static void log(String where) {
        log.info("[tx-probe] {} -> active={}, name={}, thread={}",
                where,
                TransactionSynchronizationManager.isActualTransactionActive(),
                TransactionSynchronizationManager.getCurrentTransactionName(),
                Thread.currentThread().getName());
    }
}
