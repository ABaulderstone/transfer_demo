package com.example.transfer_demo.transfers;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

public record BatchTransferRequest(@NotEmpty List<@Valid TransferRequest> transfers) {

}
