package com.example.transfer_demo.transfers;

import jakarta.validation.Valid;

import org.hibernate.resource.transaction.spi.TransactionStatus;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.transfer_demo.accounts.InsufficientFundsException;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/transfers")
public class TransferController {

    private final TransferService transferService;
    private final BatchTransferService batchTransferService;

    public TransferController(TransferService transferService, BatchTransferService batchTransferService) {
        this.transferService = transferService;
        this.batchTransferService = batchTransferService;
    }

    @PostMapping
    // unbound wildcard is gross - in reality would throw a HTTP specific exception
    ResponseEntity<?> transfer(@Valid @RequestBody TransferRequest request)
            throws InsufficientFundsException {
        Transfer transfer = transferService.transfer(request);
        if (transfer.getStatus() == TransferStatus.FAILED) {
            // again gross - would do this in a controller advice
            ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_CONTENT,
                    transfer.getFailureReason());
            problem.setTitle("Transfer Rejected");
            problem.setProperty("transferId", transfer.getId());
            return ResponseEntity.unprocessableContent().body(problem);
        }

        return ResponseEntity.created(URI.create("/api/transfers/" + transfer.getId()))
                .body(TransferResponse.from(transfer));
    }

    @PostMapping("/batch")
    public ResponseEntity<List<BatchItemResult>> batch(@Valid @RequestBody BatchTransferRequest request) {
        return ResponseEntity.ok(batchTransferService.transferAll(request.transfers()));
    }

    @GetMapping("/{id}")
    TransferResponse get(@PathVariable Long id) {
        return TransferResponse.from(transferService.get(id));
    }
}