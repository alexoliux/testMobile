package com.example.bankcards.service;

import com.example.bankcards.dto.request.CardSearchCriteria;
import com.example.bankcards.dto.request.CreateCardRequest;
import com.example.bankcards.dto.request.TransferRequest;
import com.example.bankcards.dto.request.UpdateCardStatusRequest;
import com.example.bankcards.dto.response.CardResponse;
import com.example.bankcards.dto.response.PageResponse;
import com.example.bankcards.dto.response.TransferResponse;
import org.springframework.data.domain.Pageable;

public interface CardService {

    CardResponse createCard(CreateCardRequest request);

    CardResponse updateStatus(Long cardId, UpdateCardStatusRequest request);

    CardResponse getCard(Long cardId);

    CardResponse getCardForUser(Long userId, Long cardId);

    void deleteCard(Long cardId);

    PageResponse<CardResponse> findCards(CardSearchCriteria criteria, Pageable pageable);

    PageResponse<CardResponse> findCardsForUser(Long userId, CardSearchCriteria criteria, Pageable pageable);

    CardResponse requestBlock(Long userId, Long cardId);

    TransferResponse transferBetweenOwnCards(Long userId, TransferRequest request);
}
