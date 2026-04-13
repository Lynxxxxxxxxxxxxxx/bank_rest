package com.example.bankcards.controller;

import com.example.bankcards.dto.request.CardRequest;
import com.example.bankcards.dto.response.CardResponse;
import com.example.bankcards.entity.CardStatus;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminCardControllerTest {

    @Mock
    private CardService cardService;

    @InjectMocks
    private AdminCardController adminCardController;

    private final Long CARD_ID = 1L;
    private final Long USER_ID = 100L;

    @Test
    void createCard_shouldReturnCardResponse() {
        CardRequest request = new CardRequest(USER_ID, LocalDate.now().plusYears(2), BigDecimal.valueOf(500));
        CardResponse response = new CardResponse(CARD_ID, "**** **** **** 1234", CardStatus.ACTIVE,
                BigDecimal.valueOf(500), LocalDate.now().plusYears(2));
        when(cardService.createCard(request)).thenReturn(response);
        CardResponse result = adminCardController.createCard(request);
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(CARD_ID);
        assertThat(result.status()).isEqualTo(CardStatus.ACTIVE);
        verify(cardService).createCard(request);
    }

    @Test
    void getAllCards_withoutStatus_shouldReturnPageOfCards() {
        Pageable pageable = PageRequest.of(0, 10);
        List<CardResponse> cards = List.of(
                new CardResponse(1L, "**** **** **** 1111", CardStatus.ACTIVE, BigDecimal.valueOf(100), LocalDate.now().plusYears(1)),
                new CardResponse(2L, "**** **** **** 2222", CardStatus.BLOCKED, BigDecimal.valueOf(200), LocalDate.now().plusYears(2))
        );
        Page<CardResponse> page = new PageImpl<>(cards, pageable, cards.size());
        when(cardService.getAllCards(null, pageable)).thenReturn(page);
        Page<CardResponse> result = adminCardController.getAllCards(null, pageable);
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getContent().get(0).id()).isEqualTo(1L);
        assertThat(result.getContent().get(1).id()).isEqualTo(2L);
        verify(cardService).getAllCards(null, pageable);
    }

    @Test
    void getAllCards_withStatusFilter_shouldReturnFilteredPageOfCards() {
        Pageable pageable = PageRequest.of(0, 10);
        List<CardResponse> cards = List.of(
                new CardResponse(1L, "**** **** **** 1111", CardStatus.ACTIVE, BigDecimal.valueOf(100), LocalDate.now().plusYears(1))
        );
        Page<CardResponse> page = new PageImpl<>(cards, pageable, cards.size());
        when(cardService.getAllCards(CardStatus.ACTIVE, pageable)).thenReturn(page);
        Page<CardResponse> result = adminCardController.getAllCards(CardStatus.ACTIVE, pageable);
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).status()).isEqualTo(CardStatus.ACTIVE);
        verify(cardService).getAllCards(CardStatus.ACTIVE, pageable);
    }

    @Test
    void confirmBlock_shouldCallService() {
        doNothing().when(cardService).confirmBlockCard(CARD_ID);
        adminCardController.confirmBlock(CARD_ID);
        verify(cardService).confirmBlockCard(CARD_ID);
    }

    @Test
    void rejectBlock_shouldCallService() {
        doNothing().when(cardService).rejectBlockCard(CARD_ID);
        adminCardController.rejectBlock(CARD_ID);
        verify(cardService).rejectBlockCard(CARD_ID);
    }

    @Test
    void block_shouldCallService() {
        doNothing().when(cardService).blockCard(CARD_ID);
        adminCardController.block(CARD_ID);
        verify(cardService).blockCard(CARD_ID);
    }

    @Test
    void activate_shouldCallService() {
        doNothing().when(cardService).activateCard(CARD_ID);
        adminCardController.activate(CARD_ID);
        verify(cardService).activateCard(CARD_ID);
    }

    @Test
    void softDeleteCard_shouldCallService() {
        doNothing().when(cardService).softDeleteCard(CARD_ID);
        adminCardController.softDeleteCard(CARD_ID);
        verify(cardService).softDeleteCard(CARD_ID);
    }

    @Test
    void getAllCards_withCustomPageable_shouldUseCorrectPageable() {
        Pageable pageable = PageRequest.of(2, 20);
        Page<CardResponse> emptyPage = Page.empty(pageable);
        when(cardService.getAllCards(null, pageable)).thenReturn(emptyPage);
        adminCardController.getAllCards(null, pageable);
        verify(cardService).getAllCards(null, pageable);
    }
}
