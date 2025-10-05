package com.example.bankcards.mapper;

import com.example.bankcards.dto.response.CardResponse;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.User;
import com.example.bankcards.util.CardNumberMasker;
import lombok.experimental.UtilityClass;

@UtilityClass
public class CardMapper {

    public CardResponse toResponse(Card card) {
        User owner = card.getOwner();
        Long ownerId = owner != null ? owner.getId() : null;
        String ownerName = owner != null ? owner.getFullName() : null;
        return new CardResponse(
            card.getId(),
            CardNumberMasker.mask(card.getLastFour()),
            ownerId,
            ownerName,
            card.getStatus(),
            card.isBlockRequested(),
            card.getExpirationDate(),
            card.getBalance(),
            card.getUpdatedAt()
        );
    }
}
