package com.example.bankcards.controller;

import com.example.bankcards.dto.request.CardSearchCriteria;
import com.example.bankcards.dto.request.TransferRequest;
import com.example.bankcards.dto.response.CardResponse;
import com.example.bankcards.dto.response.PageResponse;
import com.example.bankcards.dto.response.TransferResponse;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import com.example.bankcards.service.CardService;
import com.example.bankcards.service.CurrentUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cards")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','USER')")
public class UserCardController {

    private final CardService cardService;
    private final CurrentUserService currentUserService;

    @GetMapping
    public PageResponse<CardResponse> getCards(
        @RequestParam(required = false) CardStatus status,
        @RequestParam(required = false) String query,
        @RequestParam(required = false) Boolean blockRequested,
        @ParameterObject Pageable pageable
    ) {
        User user = currentUserService.getCurrentUser();
        CardSearchCriteria criteria = CardSearchCriteria.builder()
            .status(status)
            .query(query)
            .blockRequested(blockRequested)
            .build();
        return cardService.findCardsForUser(user.getId(), criteria, pageable);
    }

    @GetMapping("/{id}")
    public CardResponse getCard(@PathVariable Long id) {
        User user = currentUserService.getCurrentUser();
        return cardService.getCardForUser(user.getId(), id);
    }

    @PostMapping("/{id}/block-request")
    public CardResponse requestBlock(@PathVariable Long id) {
        User user = currentUserService.getCurrentUser();
        return cardService.requestBlock(user.getId(), id);
    }

    @PostMapping("/transfers")
    public TransferResponse transfer(@Valid @RequestBody TransferRequest request) {
        User user = currentUserService.getCurrentUser();
        return cardService.transferBetweenOwnCards(user.getId(), request);
    }
}
