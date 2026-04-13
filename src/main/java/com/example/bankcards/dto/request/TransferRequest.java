package com.example.bankcards.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record TransferRequest(

        @Schema(description = "ID of the source card (user's own card)",
                example = "1001",
                minimum = "1")
        @NotNull(message = "Source card ID is required")
        Long fromCardId,

        @Schema(description = "ID of the destination card (recipient's card)",
                example = "2056",
                minimum = "1")
        @NotNull(message = "Destination card ID is required")
        Long toCardId,

        @Schema(description = "Transfer amount (must be positive)",
                example = "1500.50",
                minimum = "0.01")
        @NotNull(message = "Amount is required")
        @Positive(message = "Amount must be positive")
        BigDecimal amount
) {}