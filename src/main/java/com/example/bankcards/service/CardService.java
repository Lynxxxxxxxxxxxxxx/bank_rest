package com.example.bankcards.service;

import com.example.bankcards.dto.request.CardRequest;
import com.example.bankcards.dto.response.CardResponse;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CardService {

    CardResponse createCard(CardRequest request);

    void blockCard(Long cartId);

    void confirmBlockCard(Long cartId);

    void rejectBlockCard(Long cartId);

    void activateCard(Long cartId);

    void softDeleteCard(Long cartId);

    Page<CardResponse> getAllCards(CardStatus status, Pageable pageable);

    Page<CardResponse> getUserCards(User user, CardStatus status, Pageable pageable);

    CardResponse getUserCardById(User user, Long cardId);

    void requestCardBlock(User user, Long cardId);

}
