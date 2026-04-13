package com.example.bankcards.service;

import com.example.bankcards.dto.request.CardRequest;
import com.example.bankcards.dto.response.CardResponse;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.ResourceNotFoundException;
import com.example.bankcards.mapper.CardMapper;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.service.impl.CardServiceImpl;
import com.example.bankcards.util.CardNumberGenerator;
import com.example.bankcards.util.EncryptionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CardServiceImplTest {

    @Mock
    private CardRepository cardRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CardMapper cardMapper;

    @Mock
    private CardNumberGenerator cardNumberGenerator;

    @Mock
    private EncryptionService encryptionService;

    @InjectMocks
    private CardServiceImpl cardService;

    private final Long CARD_ID = 1L;
    private final Long USER_ID = 100L;

    @Test
    void createCard_shouldCreateCardSuccessfully() {
        User user = new User();
        user.setId(USER_ID);
        CardRequest request = new CardRequest(USER_ID, LocalDate.now().plusYears(2), BigDecimal.valueOf(500));
        String plainNumber = "1234567890123456";
        String encryptedNumber = "encrypted123";
        Card card = new Card();
        card.setId(CARD_ID);
        card.setOwner(user);
        card.setStatus(CardStatus.ACTIVE);
        CardResponse response = new CardResponse(CARD_ID, "**** **** **** 3456", CardStatus.ACTIVE,
                BigDecimal.valueOf(500), LocalDate.now().plusYears(2));
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
        when(cardNumberGenerator.generate()).thenReturn(plainNumber);
        when(encryptionService.encryptCard(plainNumber)).thenReturn(encryptedNumber);
        when(cardRepository.save(any(Card.class))).thenReturn(card);
        when(cardMapper.toResponse(card)).thenReturn(response);
        CardResponse result = cardService.createCard(request);
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(CARD_ID);
        verify(cardRepository).save(any(Card.class));
    }

    @Test
    void createCard_whenUserNotFound_shouldThrowException() {
        CardRequest request = new CardRequest(USER_ID, LocalDate.now().plusYears(2), BigDecimal.valueOf(500));
        when(userRepository.findById(USER_ID)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> cardService.createCard(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("User not found");
    }

    @Test
    void createCard_whenExpirationDateInPast_shouldThrowException() {
        User user = new User();
        user.setId(USER_ID);
        CardRequest request = new CardRequest(USER_ID, LocalDate.now().minusDays(1), BigDecimal.valueOf(500));
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
        assertThatThrownBy(() -> cardService.createCard(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Expiration Date must be after current date");
    }

    @Test
    void blockCard_shouldBlockActiveCard() {
        Card card = new Card();
        card.setId(CARD_ID);
        card.setStatus(CardStatus.ACTIVE);
        when(cardRepository.findById(CARD_ID)).thenReturn(Optional.of(card));
        cardService.blockCard(CARD_ID);
        assertThat(card.getStatus()).isEqualTo(CardStatus.BLOCKED);
    }

    @Test
    void blockCard_whenCardAlreadyBlocked_shouldThrowException() {
        Card card = new Card();
        card.setStatus(CardStatus.BLOCKED);
        when(cardRepository.findById(CARD_ID)).thenReturn(Optional.of(card));
        assertThatThrownBy(() -> cardService.blockCard(CARD_ID))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Card is blocked");
    }

    @Test
    void blockCard_whenCardExpired_shouldThrowException() {
        Card card = new Card();
        card.setStatus(CardStatus.EXPIRED);
        when(cardRepository.findById(CARD_ID)).thenReturn(Optional.of(card));
        assertThatThrownBy(() -> cardService.blockCard(CARD_ID))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Can't block expired card");
    }

    @Test
    void blockCard_whenCardNotFound_shouldThrowException() {
        when(cardRepository.findById(CARD_ID)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> cardService.blockCard(CARD_ID))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Card not found");
    }

    @Test
    void activateCard_shouldActivatePendingBlockCard() {
        Card card = new Card();
        card.setStatus(CardStatus.PENDING_BLOCK);
        card.setExpirationDate(LocalDate.now().plusYears(1));
        when(cardRepository.findById(CARD_ID)).thenReturn(Optional.of(card));
        cardService.activateCard(CARD_ID);
        assertThat(card.getStatus()).isEqualTo(CardStatus.ACTIVE);
    }

    @Test
    void activateCard_whenCardAlreadyActive_shouldThrowException() {
        Card card = new Card();
        card.setStatus(CardStatus.ACTIVE);
        card.setExpirationDate(LocalDate.now().plusYears(1));
        when(cardRepository.findById(CARD_ID)).thenReturn(Optional.of(card));
        assertThatThrownBy(() -> cardService.activateCard(CARD_ID))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Card is already active");
    }

    @Test
    void activateCard_whenCardExpired_shouldThrowException() {
        Card card = new Card();
        card.setExpirationDate(LocalDate.now().minusDays(1));
        when(cardRepository.findById(CARD_ID)).thenReturn(Optional.of(card));
        assertThatThrownBy(() -> cardService.activateCard(CARD_ID))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Can't activate expired card");
    }

    @Test
    void softDeleteCard_shouldDeleteCard() {
        Card card = new Card();
        card.setStatus(CardStatus.ACTIVE);
        when(cardRepository.findById(CARD_ID)).thenReturn(Optional.of(card));
        cardService.softDeleteCard(CARD_ID);
        assertThat(card.getStatus()).isEqualTo(CardStatus.DELETED);
    }

    @Test
    void softDeleteCard_whenCardAlreadyDeleted_shouldThrowException() {
        Card card = new Card();
        card.setStatus(CardStatus.DELETED);
        when(cardRepository.findById(CARD_ID)).thenReturn(Optional.of(card));
        assertThatThrownBy(() -> cardService.softDeleteCard(CARD_ID))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Card is already deleted");
    }

    @Test
    void getAllCards_shouldReturnAllCards() {
        Pageable pageable = PageRequest.of(0, 10);
        List<Card> cards = List.of(new Card(), new Card());
        Page<Card> cardPage = new PageImpl<>(cards);
        when(cardRepository.findAll(pageable)).thenReturn(cardPage);
        when(cardMapper.toResponse(any(Card.class))).thenReturn(mock(CardResponse.class));
        Page<CardResponse> result = cardService.getAllCards(null, pageable);
        assertThat(result.getContent()).hasSize(2);
        verify(cardRepository).findAll(pageable);
    }

    @Test
    void getAllCards_withStatusFilter_shouldReturnFilteredCards() {
        Pageable pageable = PageRequest.of(0, 10);
        when(cardRepository.findByStatus(CardStatus.ACTIVE, pageable)).thenReturn(new PageImpl<>(List.of()));
        cardService.getAllCards(CardStatus.ACTIVE, pageable);
        verify(cardRepository).findByStatus(CardStatus.ACTIVE, pageable);
    }

    @Test
    void getUserCards_shouldReturnUserCards() {
        User user = new User();
        Pageable pageable = PageRequest.of(0, 10);
        when(cardRepository.findByOwner(user, pageable)).thenReturn(new PageImpl<>(List.of()));
        cardService.getUserCards(user, null, pageable);
        verify(cardRepository).findByOwner(user, pageable);
    }

    @Test
    void getUserCards_withStatusFilter_shouldReturnFilteredUserCards() {
        User user = new User();
        Pageable pageable = PageRequest.of(0, 10);
        when(cardRepository.findByOwnerAndStatus(user, CardStatus.ACTIVE, pageable)).thenReturn(new PageImpl<>(List.of()));
        cardService.getUserCards(user, CardStatus.ACTIVE, pageable);
        verify(cardRepository).findByOwnerAndStatus(user, CardStatus.ACTIVE, pageable);
    }

    @Test
    void getUserCardById_shouldReturnCard() {
        User user = new User();
        Card card = new Card();
        when(cardRepository.findByIdAndOwner(CARD_ID, user)).thenReturn(Optional.of(card));
        when(cardMapper.toResponse(card)).thenReturn(mock(CardResponse.class));
        CardResponse result = cardService.getUserCardById(user, CARD_ID);
        assertThat(result).isNotNull();
    }

    @Test
    void getUserCardById_whenCardNotFound_shouldThrowException() {
        User user = new User();
        when(cardRepository.findByIdAndOwner(CARD_ID, user)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> cardService.getUserCardById(user, CARD_ID))
                .isInstanceOf(ResourceNotFoundException.class);
    }


    @Test
    void requestCardBlock_shouldSetPendingStatus() {
        User user = new User();
        Card card = new Card();
        card.setStatus(CardStatus.ACTIVE);
        when(cardRepository.findByIdAndOwner(CARD_ID, user)).thenReturn(Optional.of(card));
        cardService.requestCardBlock(user, CARD_ID);
        assertThat(card.getStatus()).isEqualTo(CardStatus.PENDING_BLOCK);
    }

    @Test
    void requestCardBlock_whenCardNotActive_shouldThrowException() {
        User user = new User();
        Card card = new Card();
        card.setStatus(CardStatus.BLOCKED);
        when(cardRepository.findByIdAndOwner(CARD_ID, user)).thenReturn(Optional.of(card));
        assertThatThrownBy(() -> cardService.requestCardBlock(user, CARD_ID))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("only ACTIVE cards can be blocked");
    }


    @Test
    void confirmBlockCard_shouldBlockCard() {
        Card card = new Card();
        card.setStatus(CardStatus.PENDING_BLOCK);
        when(cardRepository.findById(CARD_ID)).thenReturn(Optional.of(card));
        cardService.confirmBlockCard(CARD_ID);
        assertThat(card.getStatus()).isEqualTo(CardStatus.BLOCKED);
    }

    @Test
    void confirmBlockCard_whenNotPending_shouldThrowException() {
        Card card = new Card();
        card.setStatus(CardStatus.ACTIVE);
        when(cardRepository.findById(CARD_ID)).thenReturn(Optional.of(card));
        assertThatThrownBy(() -> cardService.confirmBlockCard(CARD_ID))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Card must be in PENDING_BLOCK status");
    }

    @Test
    void rejectBlockCard_shouldSetActiveStatus() {
        Card card = new Card();
        card.setStatus(CardStatus.PENDING_BLOCK);
        when(cardRepository.findById(CARD_ID)).thenReturn(Optional.of(card));
        cardService.rejectBlockCard(CARD_ID);
        assertThat(card.getStatus()).isEqualTo(CardStatus.ACTIVE);
    }

    @Test
    void rejectBlockCard_whenNotPending_shouldThrowException() {
        Card card = new Card();
        card.setStatus(CardStatus.BLOCKED);
        when(cardRepository.findById(CARD_ID)).thenReturn(Optional.of(card));
        assertThatThrownBy(() -> cardService.rejectBlockCard(CARD_ID))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Card must be in PENDING_BLOCK status");
    }
}
