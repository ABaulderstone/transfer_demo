package com.example.transfer_demo.accounts;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record OpenAccountRequest(
        @NotNull @PositiveOrZero @Digits(integer = 17, fraction = 2) BigDecimal openingBalance) {
}
