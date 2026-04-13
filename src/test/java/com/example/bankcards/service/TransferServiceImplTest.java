package com.example.bankcards.service;

import com.example.bankcards.dto.request.TransferRequest;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.CardBlockedException;
import com.example.bankcards.exception.InsufficientFundsException;
import com.example.bankcards.exception.ResourceNotFoundException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.service.impl.TransferServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransferServiceImplTest {

    @Mock
    private CardRepository cardRepository;

    @InjectMocks
    private TransferServiceImpl transferService;

    private final Long USER_ID = 1L;
    private final Long FROM_CARD_ID = 100L;
    private final Long TO_CARD_ID = 200L;

    @Test
    void transfer_shouldTransferSuccessfully() {
        User user = new User();
        user.setId(USER_ID);
        TransferRequest request = new TransferRequest(FROM_CARD_ID, TO_CARD_ID, BigDecimal.valueOf(100));
        Card fromCard = new Card();
        fromCard.setId(FROM_CARD_ID);
        fromCard.setStatus(CardStatus.ACTIVE);
        fromCard.setBalance(BigDecimal.valueOf(500));
        fromCard.setExpirationDate(LocalDate.now().plusYears(1));
        Card toCard = new Card();
        toCard.setId(TO_CARD_ID);
        toCard.setStatus(CardStatus.ACTIVE);
        toCard.setBalance(BigDecimal.valueOf(200));
        toCard.setExpirationDate(LocalDate.now().plusYears(1));
        when(cardRepository.findByIdAndOwnerWithLock(FROM_CARD_ID, user)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findByIdAndOwnerWithLock(TO_CARD_ID, user)).thenReturn(Optional.of(toCard));
        transferService.transfer(user, request);
        assertThat(fromCard.getBalance()).isEqualTo(BigDecimal.valueOf(400));
        assertThat(toCard.getBalance()).isEqualTo(BigDecimal.valueOf(300));
        verify(cardRepository).findByIdAndOwnerWithLock(FROM_CARD_ID, user);
        verify(cardRepository).findByIdAndOwnerWithLock(TO_CARD_ID, user);
    }

    @Test
    void transfer_whenAmountIsNull_shouldThrowException() {
        User user = new User();
        TransferRequest request = new TransferRequest(FROM_CARD_ID, TO_CARD_ID, null);
        assertThatThrownBy(() -> transferService.transfer(user, request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("amount must be greater than or equal to 0");
        verify(cardRepository, never()).findByIdAndOwnerWithLock(any(), any());
    }

    @Test
    void transfer_whenAmountIsZero_shouldThrowException() {
        User user = new User();
        TransferRequest request = new TransferRequest(FROM_CARD_ID, TO_CARD_ID, BigDecimal.ZERO);
        assertThatThrownBy(() -> transferService.transfer(user, request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("amount must be greater than or equal to 0");

        verify(cardRepository, never()).findByIdAndOwnerWithLock(any(), any());
    }

    @Test
    void transfer_whenAmountIsNegative_shouldThrowException() {
        User user = new User();
        TransferRequest request = new TransferRequest(FROM_CARD_ID, TO_CARD_ID, BigDecimal.valueOf(-50));
        assertThatThrownBy(() -> transferService.transfer(user, request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("amount must be greater than or equal to 0");
        verify(cardRepository, never()).findByIdAndOwnerWithLock(any(), any());
    }

    @Test
    void transfer_whenSourceCardNotFound_shouldThrowException() {
        User user = new User();
        TransferRequest request = new TransferRequest(FROM_CARD_ID, TO_CARD_ID, BigDecimal.valueOf(100));
        when(cardRepository.findByIdAndOwnerWithLock(FROM_CARD_ID, user)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> transferService.transfer(user, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Source card not found");
        verify(cardRepository).findByIdAndOwnerWithLock(FROM_CARD_ID, user);
        verify(cardRepository, never()).findByIdAndOwnerWithLock(TO_CARD_ID, user);
    }

    @Test
    void transfer_whenTargetCardNotFound_shouldThrowException() {
        User user = new User();
        TransferRequest request = new TransferRequest(FROM_CARD_ID, TO_CARD_ID, BigDecimal.valueOf(100));
        Card fromCard = new Card();
        fromCard.setId(FROM_CARD_ID);
        when(cardRepository.findByIdAndOwnerWithLock(FROM_CARD_ID, user)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findByIdAndOwnerWithLock(TO_CARD_ID, user)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> transferService.transfer(user, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Target card not found");
    }

    @Test
    void transfer_whenSameCard_shouldThrowException() {
        User user = new User();
        TransferRequest request = new TransferRequest(FROM_CARD_ID, FROM_CARD_ID, BigDecimal.valueOf(100));
        Card card = new Card();
        card.setId(FROM_CARD_ID);
        card.setStatus(CardStatus.ACTIVE);
        card.setBalance(BigDecimal.valueOf(500));
        card.setExpirationDate(LocalDate.now().plusYears(1));
        when(cardRepository.findByIdAndOwnerWithLock(FROM_CARD_ID, user)).thenReturn(Optional.of(card));
        when(cardRepository.findByIdAndOwnerWithLock(FROM_CARD_ID, user)).thenReturn(Optional.of(card));
        assertThatThrownBy(() -> transferService.transfer(user, request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Can't transfer to the same card");
    }

    @Test
    void transfer_whenSourceCardNotActive_shouldThrowException() {
        User user = new User();
        TransferRequest request = new TransferRequest(FROM_CARD_ID, TO_CARD_ID, BigDecimal.valueOf(100));
        Card fromCard = new Card();
        fromCard.setId(FROM_CARD_ID);
        fromCard.setStatus(CardStatus.BLOCKED);
        fromCard.setExpirationDate(LocalDate.now().plusYears(1));
        Card toCard = new Card();
        toCard.setId(TO_CARD_ID);
        toCard.setStatus(CardStatus.ACTIVE);
        toCard.setExpirationDate(LocalDate.now().plusYears(1));
        when(cardRepository.findByIdAndOwnerWithLock(FROM_CARD_ID, user)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findByIdAndOwnerWithLock(TO_CARD_ID, user)).thenReturn(Optional.of(toCard));
        assertThatThrownBy(() -> transferService.transfer(user, request))
                .isInstanceOf(CardBlockedException.class)
                .hasMessageContaining("Card is not active");
    }

    @Test
    void transfer_whenTargetCardNotActive_shouldThrowException() {
        User user = new User();
        TransferRequest request = new TransferRequest(FROM_CARD_ID, TO_CARD_ID, BigDecimal.valueOf(100));
        Card fromCard = new Card();
        fromCard.setId(FROM_CARD_ID);
        fromCard.setStatus(CardStatus.ACTIVE);
        fromCard.setExpirationDate(LocalDate.now().plusYears(1));
        Card toCard = new Card();
        toCard.setId(TO_CARD_ID);
        toCard.setStatus(CardStatus.BLOCKED);
        toCard.setExpirationDate(LocalDate.now().plusYears(1));
        when(cardRepository.findByIdAndOwnerWithLock(FROM_CARD_ID, user)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findByIdAndOwnerWithLock(TO_CARD_ID, user)).thenReturn(Optional.of(toCard));
        assertThatThrownBy(() -> transferService.transfer(user, request))
                .isInstanceOf(CardBlockedException.class)
                .hasMessageContaining("Card is not active");
    }

    @Test
    void transfer_whenSourceCardExpired_shouldThrowException() {
        User user = new User();
        TransferRequest request = new TransferRequest(FROM_CARD_ID, TO_CARD_ID, BigDecimal.valueOf(100));
        Card fromCard = new Card();
        fromCard.setId(FROM_CARD_ID);
        fromCard.setStatus(CardStatus.ACTIVE);
        fromCard.setExpirationDate(LocalDate.now().minusDays(1));
        Card toCard = new Card();
        toCard.setId(TO_CARD_ID);
        toCard.setStatus(CardStatus.ACTIVE);
        toCard.setExpirationDate(LocalDate.now().plusYears(1));
        when(cardRepository.findByIdAndOwnerWithLock(FROM_CARD_ID, user)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findByIdAndOwnerWithLock(TO_CARD_ID, user)).thenReturn(Optional.of(toCard));
        assertThatThrownBy(() -> transferService.transfer(user, request))
                .isInstanceOf(CardBlockedException.class)
                .hasMessageContaining("Card is expired");
    }

    @Test
    void transfer_whenTargetCardExpired_shouldThrowException() {
        User user = new User();
        TransferRequest request = new TransferRequest(FROM_CARD_ID, TO_CARD_ID, BigDecimal.valueOf(100));
        Card fromCard = new Card();
        fromCard.setId(FROM_CARD_ID);
        fromCard.setStatus(CardStatus.ACTIVE);
        fromCard.setExpirationDate(LocalDate.now().plusYears(1));
        Card toCard = new Card();
        toCard.setId(TO_CARD_ID);
        toCard.setStatus(CardStatus.ACTIVE);
        toCard.setExpirationDate(LocalDate.now().minusDays(1));
        when(cardRepository.findByIdAndOwnerWithLock(FROM_CARD_ID, user)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findByIdAndOwnerWithLock(TO_CARD_ID, user)).thenReturn(Optional.of(toCard));
        assertThatThrownBy(() -> transferService.transfer(user, request))
                .isInstanceOf(CardBlockedException.class)
                .hasMessageContaining("Card is expired");
    }

    @Test
    void transfer_whenInsufficientFunds_shouldThrowException() {
        User user = new User();
        TransferRequest request = new TransferRequest(FROM_CARD_ID, TO_CARD_ID, BigDecimal.valueOf(600));
        Card fromCard = new Card();
        fromCard.setId(FROM_CARD_ID);
        fromCard.setStatus(CardStatus.ACTIVE);
        fromCard.setBalance(BigDecimal.valueOf(500));
        fromCard.setExpirationDate(LocalDate.now().plusYears(1));
        Card toCard = new Card();
        toCard.setId(TO_CARD_ID);
        toCard.setStatus(CardStatus.ACTIVE);
        toCard.setBalance(BigDecimal.valueOf(200));
        toCard.setExpirationDate(LocalDate.now().plusYears(1));
        when(cardRepository.findByIdAndOwnerWithLock(FROM_CARD_ID, user)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findByIdAndOwnerWithLock(TO_CARD_ID, user)).thenReturn(Optional.of(toCard));
        assertThatThrownBy(() -> transferService.transfer(user, request))
                .isInstanceOf(InsufficientFundsException.class);
    }
}