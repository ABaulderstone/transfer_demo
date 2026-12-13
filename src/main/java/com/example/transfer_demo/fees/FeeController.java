package com.example.transfer_demo.fees;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.transfer_demo.accounts.InsufficientFundsException;

@RestController
public class FeeController {

    private final FeeService feeService;

    public FeeController(FeeService feeService) {
        this.feeService = feeService;
    }

    @PostMapping("/api/clients/{clientId}/fee-run")
    FeeRunResponse chargeClient(@PathVariable Long clientId, @Valid @RequestBody FeeRunRequest request)
            throws InsufficientFundsException {
        return new FeeRunResponse(clientId, feeService.chargeClient(clientId, request));
    }
}