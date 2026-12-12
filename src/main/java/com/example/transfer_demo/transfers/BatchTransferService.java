package com.example.transfer_demo.transfers;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.transfer_demo.accounts.InsufficientFundsException;
import com.example.transfer_demo.common.TxProbe;

import jakarta.transaction.Transactional;

@Service
public class BatchTransferService {
    private final TransferService transferService;

    public BatchTransferService(TransferService transferService) {
        this.transferService = transferService;
    }

    public List<BatchItemResult> transferAll(List<TransferRequest> requests) {
        TxProbe.log("BatchTransferService.transferAll");
        List<BatchItemResult> results = new ArrayList<>();
        for (TransferRequest request : requests) {
            try {
                Transfer transfer = transferService.transfer(request); // call to another service means it goes through
                                                                       // the proxy and properly applies transactional
                results.add(BatchItemResult.completed(transfer.getId()));
            } catch (InsufficientFundsException | RuntimeException e) {
                results.add(BatchItemResult.failed(e.getMessage()));
            }
        }
        return results;
    }
}
