package com.example.bankcards.controller;

import com.example.bankcards.dto.response.CardResponse;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.security.CustomUserDetails;
import com.example.bankcards.service.CardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@PreAuthorize("hasRole('USER')")
@RestController
@RequestMapping("/api/cards")
@RequiredArgsConstructor
@Tag(name = "Cards", description = "Bank card management operations for authenticated users")
public class CardController {

    private final CardService cardService;

    @GetMapping
    @Operation(summary = "Get user's cards",
            description = "Returns paginated list of user's card with optional status filter")
    public Page<CardResponse> getUserCards(
            @RequestParam(required = false) CardStatus status,
            Pageable pageable,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        return cardService.getUserCards(userDetails.getUser(), status, pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get card by id",
            description = "Returns detailed information about card")
    public CardResponse getUserCard(@PathVariable Long id) {
        return cardService.getUserCardById(getCurrentUser(), id);
    }

    @PostMapping("/{id}/block-request")
    @Operation(summary = "Request for blocking card",
            description = "Submit a request to block the specified card for administrator review")
    public void requestBlock(@PathVariable Long id,
                             @AuthenticationPrincipal CustomUserDetails userDetails) {
        cardService.requestCardBlock(userDetails.getUser(), id);
    }

    private User getCurrentUser() {
        User user = new User();
        user.setId(1L);
        user.setRole(Role.USER);
        return user;
    }
}