package com.example.transfer_demo.transfers;

import java.math.BigDecimal;

public record TransferCompleted(Long transferId, String clientEmail, BigDecimal amount) {

}
