package com.example.transfer_demo.fees;

import java.math.BigDecimal;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record FeeRunRequest(@NotNull Long feeAccountId,
        @NotNull @Positive @Digits(integer = 17, fraction = 2) BigDecimal amountPerAccount) {
}