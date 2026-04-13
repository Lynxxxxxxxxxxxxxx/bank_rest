package com.example.bankcards.controller;

import com.example.bankcards.dto.request.CardRequest;
import com.example.bankcards.dto.response.CardResponse;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.service.CardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@PreAuthorize("hasRole('ADMIN')")
@RestController
@RequestMapping("/api/admin/cards")
@RequiredArgsConstructor
@Tag(name = "Administrator's management", description = "Endpoints for managing cards")
public class AdminCardController {

    private final CardService cardService;

    @PostMapping
    @Operation(summary = "Create card", description = "Return new card")
    public CardResponse createCard(@RequestBody @Valid CardRequest cardRequest) {
        return cardService.createCard(cardRequest);
    }

    @GetMapping
    @Operation(summary = "Get all cards", description = "Search cards by status")
    public Page<CardResponse> getAllCards(
            @RequestParam(required = false) CardStatus status,
            Pageable pageable
    ) {
        return cardService.getAllCards(status, pageable);
    }

    @PostMapping("/{id}/confirm-block")
    @Operation(summary = "Confirm block card", description = "Operation for confirm block. Using for PENDING_BLOCK")
    public void confirmBlock(@PathVariable Long id) {
        cardService.confirmBlockCard(id);
    }

    @PostMapping("/{id}/reject-block")
    @Operation(summary = "Reject block card", description = "Operation give ACTIVE status for PENDING_BLOCK")
    public void rejectBlock(@PathVariable Long id) {
        cardService.rejectBlockCard(id);
    }

    @PostMapping("/{id}/block")
    @Operation(summary = "Block card", description = "Blocking card by id")
    public void block(@PathVariable Long id) {
        cardService.blockCard(id);
    }

    @PostMapping("/{id}/activate")
    @Operation(summary = "Activate card", description = "Operation for activate card")
    public void activate(@PathVariable Long id) {
        cardService.activateCard(id);
    }

    @DeleteMapping("{id}")
    @Operation(summary = "delete card", description = "Operation for delete card (soft delete)")
    public void softDeleteCard(@PathVariable Long id) {
        cardService.softDeleteCard(id);
    }
}


