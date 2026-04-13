package com.example.bankcards.service.impl;

import com.example.bankcards.dto.request.CardRequest;
import com.example.bankcards.dto.response.CardResponse;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.ResourceNotFoundException;
import com.example.bankcards.mapper.CardMapper;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.util.CardNumberGenerator;
import com.example.bankcards.service.CardService;
import com.example.bankcards.util.EncryptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.beanvalidation.SpringValidatorAdapter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class CardServiceImpl implements CardService {

    private final CardRepository cardRepository;
    private final UserRepository userRepository;
    private final CardMapper cardMapper;
    private final CardNumberGenerator cardNumberGenerator;
    private final EncryptionService encryptionService;
    private final SpringValidatorAdapter springValidatorAdapter;

    @Override
    @Transactional
    public CardResponse createCard(CardRequest request) {
        User owner = userRepository.findById(request.ownerId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found with id: " + request.ownerId()));
        if (request.expirationDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Expiration Date must be after current date");
        }
        String plainCardNumber = cardNumberGenerator.generate();
        String encryptedCardNumber = encryptionService.encryptCard(plainCardNumber);
        String lastFourDigits = plainCardNumber.substring(12);

        Card card = new Card();
        card.setOwner(owner);
        card.setEncryptedCardNumber(encryptedCardNumber);
        card.setLastFourDigits(lastFourDigits);
        card.setExpirationDate(request.expirationDate());
        card.setStatus(CardStatus.ACTIVE);
        card.setBalance(
                request.initialBalance() != null
                        ? request.initialBalance()
                        : BigDecimal.ZERO
        );

        Card saved = cardRepository.save(card);
        return cardMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void blockCard(Long cardId) {
        Card card = getCardOrThrow(cardId);
        if (card.getStatus() == CardStatus.BLOCKED) {
            throw new IllegalStateException("Card is blocked");
        }
        if (card.getStatus() == CardStatus.EXPIRED) {
            throw new IllegalStateException("Can't block expired card");
        }
        if (card.getStatus() == CardStatus.DELETED) {
            throw new IllegalStateException("Can't block deleted card");
        }
        card.setStatus(CardStatus.BLOCKED);
    }

    @Override
    @Transactional
    public void activateCard(Long cardId) {
        Card card = getCardOrThrow(cardId);

        if (card.getExpirationDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Can't activate expired card");
        }
        if (card.getStatus() == CardStatus.ACTIVE) {
            throw new IllegalStateException("Card is already active");
        }
        if (card.getStatus() == CardStatus.DELETED) {
            throw new IllegalStateException("Can't activate deleted card");
        }
        card.setStatus(CardStatus.ACTIVE);
    }

    @Override
    @Transactional
    public void softDeleteCard(Long cardId) {
        Card card = getCardOrThrow(cardId);
        if (card.getStatus() == CardStatus.DELETED) {
            throw new IllegalStateException("Card is already deleted");
        }
        card.setStatus(CardStatus.DELETED);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CardResponse> getAllCards(CardStatus status, Pageable pageable) {
        Page<Card> page = (status == null)
                ? cardRepository.findAll(pageable)
                : cardRepository.findByStatus(status, pageable);
        return page.map(cardMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CardResponse> getUserCards(User user, CardStatus status, Pageable pageable) {
        Page<Card> page = (status == null)
                ? cardRepository.findByOwner(user, pageable)
                : cardRepository.findByOwnerAndStatus(user, status, pageable);
        return page.map(cardMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public CardResponse getUserCardById(User user, Long cardId) {
        Card card = cardRepository.findByIdAndOwner(cardId, user)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found with id: " + cardId));
        return cardMapper.toResponse(card);
    }

    @Override
    @Transactional
    public void requestCardBlock(User user, Long cardId) {
        Card card = cardRepository.findByIdAndOwner(cardId, user)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found with id: " + cardId));
        if (card.getStatus() != CardStatus.ACTIVE) {
            throw new IllegalStateException("only ACTIVE cards can be blocked");
        }
        card.setStatus(CardStatus.PENDING_BLOCK);
    }

    @Override
    @Transactional
    public void confirmBlockCard(Long cardId) {
        Card card = getCardOrThrow(cardId);
        if (card.getStatus() != CardStatus.PENDING_BLOCK) {
            throw new IllegalStateException("Card must be in PENDING_BLOCK status");
        }
        card.setStatus(CardStatus.BLOCKED);
    }

    @Override
    @Transactional
    public void rejectBlockCard(Long cardId) {
        Card card = getCardOrThrow(cardId);
        if (card.getStatus() != CardStatus.PENDING_BLOCK) {
            throw new IllegalStateException("Card must be in PENDING_BLOCK status");
        }
        card.setStatus(CardStatus.ACTIVE);
    }

    private Card getCardOrThrow(Long cardId) {
        return cardRepository.findById(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found with id: " + cardId));
    }
}