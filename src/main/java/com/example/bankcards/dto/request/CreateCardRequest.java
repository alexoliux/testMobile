package com.example.bankcards.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateCardRequest(
    @NotBlank @Pattern(regexp = "\\d{16}") String cardNumber,
    @NotNull @Positive Long ownerId,
    @NotNull LocalDate expirationDate,
    @NotNull @DecimalMin("0.00") BigDecimal balance
) {
}
