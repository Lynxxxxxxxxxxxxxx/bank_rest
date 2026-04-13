package com.example.bankcards.controller;

import com.example.bankcards.dto.response.CardResponse;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.security.CustomUserDetails;
import com.example.bankcards.service.CardService;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CardControllerTest {

    @Mock
    private CardService cardService;

    @InjectMocks
    private CardController cardController;

    private final Long CARD_ID = 1L;
    private final Long USER_ID = 100L;

    private User createTestUser() {
        User user = new User();
        user.setId(USER_ID);
        user.setRole(Role.USER);
        return user;
    }

    private CustomUserDetails createTestUserDetails() {
        return new CustomUserDetails(createTestUser());
    }

    private CardResponse createTestCardResponse(Long id, CardStatus status) {
        return new CardResponse(
                id,
                "**** **** **** " + id,
                status,
                BigDecimal.valueOf(1000),
                LocalDate.now().plusYears(2)
        );
    }

    @Test
    void getUserCards_shouldReturnPageOfUserCards() {
        CustomUserDetails userDetails = createTestUserDetails();
        Pageable pageable = PageRequest.of(0, 10);

        List<CardResponse> cards = List.of(
                createTestCardResponse(1L, CardStatus.ACTIVE),
                createTestCardResponse(2L, CardStatus.ACTIVE)
        );
        Page<CardResponse> page = new PageImpl<>(cards, pageable, cards.size());

        when(cardService.getUserCards(userDetails.getUser(), null, pageable)).thenReturn(page);
        Page<CardResponse> result = cardController.getUserCards(null, pageable, userDetails);
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getContent().get(0).id()).isEqualTo(1L);
        assertThat(result.getContent().get(1).id()).isEqualTo(2L);
        verify(cardService).getUserCards(userDetails.getUser(), null, pageable);
    }

    @Test
    void getUserCards_withStatusFilter_shouldReturnFilteredPage() {
        CustomUserDetails userDetails = createTestUserDetails();
        Pageable pageable = PageRequest.of(0, 10);
        CardStatus status = CardStatus.ACTIVE;

        List<CardResponse> cards = List.of(
                createTestCardResponse(1L, CardStatus.ACTIVE)
        );
        Page<CardResponse> page = new PageImpl<>(cards, pageable, cards.size());
        when(cardService.getUserCards(userDetails.getUser(), status, pageable)).thenReturn(page);
        Page<CardResponse> result = cardController.getUserCards(status, pageable, userDetails);
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).status()).isEqualTo(CardStatus.ACTIVE);
        verify(cardService).getUserCards(userDetails.getUser(), status, pageable);
    }

    @Test
    void getUserCards_withPendingBlockStatus_shouldReturnPendingCards() {
        CustomUserDetails userDetails = createTestUserDetails();
        Pageable pageable = PageRequest.of(0, 10);
        CardStatus status = CardStatus.PENDING_BLOCK;
        List<CardResponse> cards = List.of(
                createTestCardResponse(1L, CardStatus.PENDING_BLOCK)
        );
        Page<CardResponse> page = new PageImpl<>(cards, pageable, cards.size());
        when(cardService.getUserCards(userDetails.getUser(), status, pageable)).thenReturn(page);
        Page<CardResponse> result = cardController.getUserCards(status, pageable, userDetails);
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).status()).isEqualTo(CardStatus.PENDING_BLOCK);
        verify(cardService).getUserCards(userDetails.getUser(), status, pageable);
    }

    @Test
    void getUserCards_withBlockedStatus_shouldReturnBlockedCards() {
        CustomUserDetails userDetails = createTestUserDetails();
        Pageable pageable = PageRequest.of(0, 10);
        CardStatus status = CardStatus.BLOCKED;
        List<CardResponse> cards = List.of(
                createTestCardResponse(1L, CardStatus.BLOCKED)
        );
        Page<CardResponse> page = new PageImpl<>(cards, pageable, cards.size());
        when(cardService.getUserCards(userDetails.getUser(), status, pageable)).thenReturn(page);
        Page<CardResponse> result = cardController.getUserCards(status, pageable, userDetails);
        assertThat(result).isNotNull();
        assertThat(result.getContent().get(0).status()).isEqualTo(CardStatus.BLOCKED);
        verify(cardService).getUserCards(userDetails.getUser(), status, pageable);
    }

    @Test
    void getUserCards_withCustomPageable_shouldUseCorrectPageable() {
        CustomUserDetails userDetails = createTestUserDetails();
        Pageable pageable = PageRequest.of(2, 20);
        Page<CardResponse> emptyPage = Page.empty(pageable);
        when(cardService.getUserCards(userDetails.getUser(), null, pageable)).thenReturn(emptyPage);
        cardController.getUserCards(null, pageable, userDetails);
        verify(cardService).getUserCards(userDetails.getUser(), null, pageable);
    }

    @Test
    void getUserCards_whenNoCards_shouldReturnEmptyPage() {
        CustomUserDetails userDetails = createTestUserDetails();
        Pageable pageable = PageRequest.of(0, 10);
        Page<CardResponse> emptyPage = Page.empty(pageable);
        when(cardService.getUserCards(userDetails.getUser(), null, pageable)).thenReturn(emptyPage);
        Page<CardResponse> result = cardController.getUserCards(null, pageable, userDetails);
        assertThat(result).isNotNull();
        assertThat(result.getContent()).isEmpty();
        verify(cardService).getUserCards(userDetails.getUser(), null, pageable);
    }

    @Test
    void getUserCard_shouldReturnCardById() {
        CardResponse expectedResponse = createTestCardResponse(CARD_ID, CardStatus.ACTIVE);
        when(cardService.getUserCardById(any(User.class), eq(CARD_ID))).thenReturn(expectedResponse);
        CardResponse result = cardController.getUserCard(CARD_ID);
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(CARD_ID);
        assertThat(result.status()).isEqualTo(CardStatus.ACTIVE);
        verify(cardService).getUserCardById(any(User.class), eq(CARD_ID));
    }

    @Test
    void getUserCard_withDifferentId_shouldReturnCorrectCard() {
        Long differentId = 5L;
        CardResponse expectedResponse = createTestCardResponse(differentId, CardStatus.BLOCKED);
        when(cardService.getUserCardById(any(User.class), eq(differentId))).thenReturn(expectedResponse);
        CardResponse result = cardController.getUserCard(differentId);
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(differentId);
        assertThat(result.status()).isEqualTo(CardStatus.BLOCKED);
        verify(cardService).getUserCardById(any(User.class), eq(differentId));
    }

    @Test
    void requestBlock_shouldCallService() {
        CustomUserDetails userDetails = createTestUserDetails();
        doNothing().when(cardService).requestCardBlock(userDetails.getUser(), CARD_ID);
        cardController.requestBlock(CARD_ID, userDetails);
        verify(cardService).requestCardBlock(userDetails.getUser(), CARD_ID);
    }

    @Test
    void requestBlock_withDifferentCardId_shouldCallServiceWithCorrectId() {
        CustomUserDetails userDetails = createTestUserDetails();
        Long differentId = 10L;
        doNothing().when(cardService).requestCardBlock(userDetails.getUser(), differentId);
        cardController.requestBlock(differentId, userDetails);
        verify(cardService).requestCardBlock(userDetails.getUser(), differentId);
    }

    @Test
    void requestBlock_shouldNotModifyCardDirectly() {
        CustomUserDetails userDetails = createTestUserDetails();
        cardController.requestBlock(CARD_ID, userDetails);
        verify(cardService, times(1)).requestCardBlock(userDetails.getUser(), CARD_ID);
        verifyNoMoreInteractions(cardService);
    }
}
