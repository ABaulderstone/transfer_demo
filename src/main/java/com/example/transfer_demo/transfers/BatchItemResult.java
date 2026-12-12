package com.example.transfer_demo.transfers;

public record BatchItemResult(Long transferId, String error) {

    public static BatchItemResult completed(Long transferId) {
        return new BatchItemResult(transferId, null);
    }

    public static BatchItemResult failed(String error) {
        return new BatchItemResult(null, error);
    }
}
