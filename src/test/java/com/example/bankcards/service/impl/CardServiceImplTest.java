package com.example.bankcards.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.bankcards.dto.request.CreateCardRequest;
import com.example.bankcards.dto.request.TransferRequest;
import com.example.bankcards.dto.request.UpdateCardStatusRequest;
import com.example.bankcards.dto.response.CardResponse;
import com.example.bankcards.dto.response.TransferResponse;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.CardTransfer;
import com.example.bankcards.entity.User;
import com.example.bankcards.entity.UserRole;
import com.example.bankcards.exception.BadRequestException;
import com.example.bankcards.exception.ConflictException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.CardTransferRepository;
import com.example.bankcards.repository.UserRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CardServiceImplTest {

    @Mock
    private CardRepository cardRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private CardTransferRepository transferRepository;

    private CardServiceImpl cardService;

    @BeforeEach
    void setUp() {
        cardService = new CardServiceImpl(cardRepository, userRepository, transferRepository);
    }

    @Test
    void createCard_ShouldPersistCard_WhenDataValid() {
        User owner = buildUser(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(cardRepository.findByCardNumberHash(any())).thenReturn(Optional.empty());
        when(cardRepository.save(any(Card.class))).thenAnswer(invocation -> {
            Card card = invocation.getArgument(0);
            card.setId(42L);
            return card;
        });

        CreateCardRequest request = new CreateCardRequest(
            "1234567890123456",
            1L,
            LocalDate.now().plusYears(1),
            new BigDecimal("100.00")
        );

        CardResponse response = cardService.createCard(request);

        assertThat(response.id()).isEqualTo(42L);
        assertThat(response.maskedNumber()).isEqualTo("**** **** **** 3456");
        verify(cardRepository).save(any(Card.class));
    }

    @Test
    void createCard_ShouldThrow_WhenCardAlreadyExists() {
        User owner = buildUser(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(cardRepository.findByCardNumberHash(any())).thenReturn(Optional.of(new Card()));

        CreateCardRequest request = new CreateCardRequest(
            "1234567890123456",
            1L,
            LocalDate.now().plusYears(1),
            new BigDecimal("100.00")
        );

        assertThatThrownBy(() -> cardService.createCard(request))
            .isInstanceOf(ConflictException.class);
        verify(cardRepository, never()).save(any(Card.class));
    }

    @Test
    void requestBlock_ShouldFlagCard() {
        Card card = buildCard(10L, 1L, new BigDecimal("200.00"));
        when(cardRepository.findByIdAndOwnerId(10L, 1L)).thenReturn(Optional.of(card));

        CardResponse response = cardService.requestBlock(1L, 10L);

        assertThat(response.blockRequested()).isTrue();
    }

    @Test
    void requestBlock_ShouldThrow_WhenAlreadyRequested() {
        Card card = buildCard(10L, 1L, new BigDecimal("200.00"));
        card.setBlockRequested(true);
        when(cardRepository.findByIdAndOwnerId(10L, 1L)).thenReturn(Optional.of(card));

        assertThatThrownBy(() -> cardService.requestBlock(1L, 10L))
            .isInstanceOf(BadRequestException.class);
    }

    @Test
    void transferBetweenOwnCards_ShouldMoveFunds() {
        Card fromCard = buildCard(10L, 1L, new BigDecimal("500.00"));
        Card toCard = buildCard(11L, 1L, new BigDecimal("100.00"));

        when(cardRepository.findByIdAndOwnerId(10L, 1L)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findByIdAndOwnerId(11L, 1L)).thenReturn(Optional.of(toCard));
        when(transferRepository.save(any(CardTransfer.class))).thenAnswer(invocation -> {
            CardTransfer transfer = invocation.getArgument(0);
            transfer.setId(100L);
            return transfer;
        });

        TransferRequest request = new TransferRequest(10L, 11L, new BigDecimal("50.15"));

        TransferResponse response = cardService.transferBetweenOwnCards(1L, request);

        assertThat(response.id()).isEqualTo(100L);
        assertThat(fromCard.getBalance()).isEqualByComparingTo("449.85");
        assertThat(toCard.getBalance()).isEqualByComparingTo("150.15");

        ArgumentCaptor<CardTransfer> transferCaptor = ArgumentCaptor.forClass(CardTransfer.class);
        verify(transferRepository).save(transferCaptor.capture());
        assertThat(transferCaptor.getValue().getAmount()).isEqualByComparingTo("50.15");
    }

    @Test
    void transferBetweenOwnCards_ShouldThrow_WhenInsufficientFunds() {
        Card fromCard = buildCard(10L, 1L, new BigDecimal("10.00"));
        Card toCard = buildCard(11L, 1L, new BigDecimal("100.00"));

        when(cardRepository.findByIdAndOwnerId(10L, 1L)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findByIdAndOwnerId(11L, 1L)).thenReturn(Optional.of(toCard));

        TransferRequest request = new TransferRequest(10L, 11L, new BigDecimal("50.00"));

        assertThatThrownBy(() -> cardService.transferBetweenOwnCards(1L, request))
            .isInstanceOf(BadRequestException.class);
        verify(transferRepository, never()).save(any());
    }

    @Test
    void updateStatus_ShouldUpdateCardStatus() {
        Card card = buildCard(5L, 1L, new BigDecimal("100.00"));
        when(cardRepository.findById(5L)).thenReturn(Optional.of(card));

        CardResponse response = cardService.updateStatus(5L, new UpdateCardStatusRequest(CardStatus.BLOCKED));

        assertThat(response.status()).isEqualTo(CardStatus.BLOCKED);
        assertThat(response.blockRequested()).isFalse();
    }

    private User buildUser(Long id) {
        return User.builder()
            .id(id)
            .username("user" + id)
            .password("secret")
            .fullName("Test User")
            .enabled(true)
            .roles(new HashSet<>(Set.of(UserRole.USER)))
            .build();
    }

    private Card buildCard(Long id, Long ownerId, BigDecimal balance) {
        User owner = buildUser(ownerId);
        Card card = Card.builder()
            .id(id)
            .cardNumber("1234567890123456")
            .cardNumberHash("hash" + id)
            .lastFour("3456")
            .owner(owner)
            .expirationDate(LocalDate.now().plusYears(1))
            .status(CardStatus.ACTIVE)
            .blockRequested(false)
            .balance(balance)
            .build();
        return card;
    }
}
