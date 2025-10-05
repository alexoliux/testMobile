package com.example.bankcards.dto.response;

import com.example.bankcards.entity.CardStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record CardResponse(
    Long id,
    String maskedNumber,
    Long ownerId,
    String ownerName,
    CardStatus status,
    boolean blockRequested,
    LocalDate expirationDate,
    BigDecimal balance,
    LocalDateTime updatedAt
) {
}
