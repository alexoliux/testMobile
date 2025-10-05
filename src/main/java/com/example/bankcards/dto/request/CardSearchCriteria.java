package com.example.bankcards.dto.request;

import com.example.bankcards.entity.CardStatus;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class CardSearchCriteria {
    Long ownerId;
    CardStatus status;
    String query;
    Boolean blockRequested;
}
