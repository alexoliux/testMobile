package com.example.bankcards.service.impl;

import com.example.bankcards.dto.request.CardSearchCriteria;
import com.example.bankcards.dto.request.CreateCardRequest;
import com.example.bankcards.dto.request.TransferRequest;
import com.example.bankcards.dto.request.UpdateCardStatusRequest;
import com.example.bankcards.dto.response.CardResponse;
import com.example.bankcards.dto.response.PageResponse;
import com.example.bankcards.dto.response.TransferResponse;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.CardTransfer;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.BadRequestException;
import com.example.bankcards.exception.ConflictException;
import com.example.bankcards.exception.ForbiddenOperationException;
import com.example.bankcards.exception.ResourceNotFoundException;
import com.example.bankcards.mapper.CardMapper;
import com.example.bankcards.mapper.PageMapper;
import com.example.bankcards.mapper.TransferMapper;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.CardSpecifications;
import com.example.bankcards.repository.CardTransferRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.service.CardService;
import com.example.bankcards.util.HashingUtil;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class CardServiceImpl implements CardService {

    private final CardRepository cardRepository;
    private final UserRepository userRepository;
    private final CardTransferRepository transferRepository;

    @Override
    public CardResponse createCard(CreateCardRequest request) {
        User owner = userRepository.findById(request.ownerId())
            .orElseThrow(() -> new ResourceNotFoundException("User not found: " + request.ownerId()));
        validateExpiration(request.expirationDate());
        String hash = HashingUtil.sha256(request.cardNumber());
        if (cardRepository.findByCardNumberHash(hash).isPresent()) {
            throw new ConflictException("Card with provided number already exists");
        }
        CardStatus status = deriveStatus(request.expirationDate());
        Card card = Card.builder()
            .cardNumber(request.cardNumber())
            .cardNumberHash(hash)
            .lastFour(request.cardNumber().substring(request.cardNumber().length() - 4))
            .owner(owner)
            .expirationDate(request.expirationDate())
            .status(status)
            .blockRequested(false)
            .balance(normalizeAmount(request.balance()))
            .build();
        Card saved = cardRepository.save(card);
        return CardMapper.toResponse(saved);
    }

    @Override
    public CardResponse updateStatus(Long cardId, UpdateCardStatusRequest request) {
        Card card = getCardEntity(cardId);
        card.setStatus(request.status());
        if (card.getStatus() == CardStatus.BLOCKED) {
            card.setBlockRequested(false);
        }
        return CardMapper.toResponse(card);
    }

    @Override
    @Transactional(readOnly = true)
    public CardResponse getCard(Long cardId) {
        Card card = getCardEntity(cardId);
        return CardMapper.toResponse(card);
    }

    @Override
    @Transactional(readOnly = true)
    public CardResponse getCardForUser(Long userId, Long cardId) {
        Card card = cardRepository.findByIdAndOwnerId(cardId, userId)
            .orElseThrow(() -> new ResourceNotFoundException("Card not found for user"));
        return CardMapper.toResponse(card);
    }

    @Override
    public void deleteCard(Long cardId) {
        Card card = getCardEntity(cardId);
        cardRepository.delete(card);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<CardResponse> findCards(CardSearchCriteria criteria, Pageable pageable) {
        Specification<Card> specification = CardSpecifications.withCriteria(defaultCriteria(criteria));
        Page<Card> page = cardRepository.findAll(specification, pageable);
        return PageMapper.toResponse(page, CardMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<CardResponse> findCardsForUser(Long userId, CardSearchCriteria criteria, Pageable pageable) {
        CardSearchCriteria userCriteria = CardSearchCriteria.builder()
            .ownerId(userId)
            .status(criteria != null ? criteria.getStatus() : null)
            .query(criteria != null ? criteria.getQuery() : null)
            .blockRequested(criteria != null ? criteria.getBlockRequested() : null)
            .build();
        Specification<Card> specification = CardSpecifications.withCriteria(userCriteria);
        Page<Card> page = cardRepository.findAll(specification, pageable);
        return PageMapper.toResponse(page, CardMapper::toResponse);
    }

    @Override
    public CardResponse requestBlock(Long userId, Long cardId) {
        Card card = cardRepository.findByIdAndOwnerId(cardId, userId)
            .orElseThrow(() -> new ResourceNotFoundException("Card not found for user"));
        if (card.getStatus() == CardStatus.BLOCKED) {
            throw new BadRequestException("Card already blocked");
        }
        if (card.isBlockRequested()) {
            throw new BadRequestException("Block request already submitted");
        }
        card.setBlockRequested(true);
        return CardMapper.toResponse(card);
    }

    @Override
    public TransferResponse transferBetweenOwnCards(Long userId, TransferRequest request) {
        if (Objects.equals(request.fromCardId(), request.toCardId())) {
            throw new BadRequestException("Source and destination cards must differ");
        }
        Card fromCard = cardRepository.findByIdAndOwnerId(request.fromCardId(), userId)
            .orElseThrow(() -> new ResourceNotFoundException("Source card not found"));
        Card toCard = cardRepository.findByIdAndOwnerId(request.toCardId(), userId)
            .orElseThrow(() -> new ResourceNotFoundException("Destination card not found"));
        validateCardStatus(fromCard);
        validateCardStatus(toCard);
        BigDecimal amount = normalizeAmount(request.amount());
        if (fromCard.getBalance().compareTo(amount) < 0) {
            throw new BadRequestException("Insufficient funds");
        }
        fromCard.setBalance(normalizeAmount(fromCard.getBalance().subtract(amount)));
        toCard.setBalance(normalizeAmount(toCard.getBalance().add(amount)));
        CardTransfer transfer = CardTransfer.builder()
            .fromCard(fromCard)
            .toCard(toCard)
            .initiatedBy(fromCard.getOwner())
            .amount(amount)
            .build();
        transferRepository.save(transfer);
        return TransferMapper.toResponse(transfer);
    }

    private void validateCardStatus(Card card) {
        if (card.getStatus() != CardStatus.ACTIVE) {
            throw new ForbiddenOperationException("Card must be active to perform this operation");
        }
        if (card.getExpirationDate().isBefore(LocalDate.now())) {
            throw new ForbiddenOperationException("Card has expired");
        }
    }

    private void validateExpiration(LocalDate expirationDate) {
        if (expirationDate.isBefore(LocalDate.now())) {
            throw new BadRequestException("Expiration date must be in the future");
        }
    }

    private CardStatus deriveStatus(LocalDate expirationDate) {
        return expirationDate.isBefore(LocalDate.now()) ? CardStatus.EXPIRED : CardStatus.ACTIVE;
    }

    private CardSearchCriteria defaultCriteria(CardSearchCriteria criteria) {
        if (criteria == null) {
            return CardSearchCriteria.builder().build();
        }
        return criteria;
    }

    private BigDecimal normalizeAmount(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP);
    }

    private Card getCardEntity(Long cardId) {
        return cardRepository.findById(cardId)
            .orElseThrow(() -> new ResourceNotFoundException("Card not found: " + cardId));
    }
}
