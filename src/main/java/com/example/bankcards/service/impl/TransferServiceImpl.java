package com.example.bankcards.service.impl;

import com.example.bankcards.dto.request.TransferRequest;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.CardBlockedException;
import com.example.bankcards.exception.InsufficientFundsException;
import com.example.bankcards.exception.ResourceNotFoundException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.service.TransferService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class TransferServiceImpl implements TransferService {

    private final CardRepository cardRepository;

    @Transactional
    @Override
    public void transfer(User user, TransferRequest transferRequest) {
        if (transferRequest.amount() == null || transferRequest.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("amount must be greater than or equal to 0");
        }
        Card from = cardRepository.findByIdAndOwnerWithLock(
                        transferRequest.fromCardId(), user)
                .orElseThrow(() -> new ResourceNotFoundException("Source card not found"));
        Card to = cardRepository.findByIdAndOwnerWithLock(
                        transferRequest.toCardId(), user)
                .orElseThrow(() -> new ResourceNotFoundException("Target card not found"));
        validate(from, to, transferRequest.amount());
        from.setBalance(from.getBalance().subtract(transferRequest.amount()));
        to.setBalance(to.getBalance().add(transferRequest.amount()));
    }

    private void validate(Card from, Card to, BigDecimal amount) {
        if (from.getId().equals(to.getId())) {
            throw new IllegalArgumentException("Can't transfer to the same card");
        }
        if (from.getStatus() != CardStatus.ACTIVE || to.getStatus() != CardStatus.ACTIVE) {
            throw new CardBlockedException("Card is not active");
        }
        if (from.getExpirationDate().isBefore(LocalDate.now())
                || to.getExpirationDate().isBefore(LocalDate.now())) {
            throw new CardBlockedException("Card is expired");
        }
        if (from.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException();
        }
    }
}