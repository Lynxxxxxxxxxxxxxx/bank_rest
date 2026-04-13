package com.example.bankcards.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CardRequest(

        @Schema(description = "ID of the card owner (user)",
                example = "42",
                minimum = "1")
        @NotNull(message = "Owner ID is required")
        Long ownerId,

        @Schema(description = "Card expiration date (must be in the future)",
                example = "2028-12-31",
                format = "date")
        @NotNull(message = "Expiration date is required")
        @Future(message = "Expiration date must be in the future")
        LocalDate expirationDate,

        @Schema(description = "Initial balance for the new card",
                example = "1000.00",
                minimum = "0")
        @PositiveOrZero(message = "Initial balance cannot be negative")
        BigDecimal initialBalance

) {
}