package com.example.bankcards.mapper;

import com.example.bankcards.dto.response.TransferResponse;
import com.example.bankcards.entity.CardTransfer;
import lombok.experimental.UtilityClass;

@UtilityClass
public class TransferMapper {

    public TransferResponse toResponse(CardTransfer transfer) {
        return new TransferResponse(
            transfer.getId(),
            transfer.getFromCard().getId(),
            transfer.getToCard().getId(),
            transfer.getAmount(),
            transfer.getExecutedAt()
        );
    }
}
