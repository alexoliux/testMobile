package com.example.bankcards.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record TransferRequest(
    @NotNull @Positive Long fromCardId,
    @NotNull @Positive Long toCardId,
    @NotNull @DecimalMin("0.01") BigDecimal amount
) {
}
