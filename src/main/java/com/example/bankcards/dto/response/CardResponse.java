package com.example.bankcards.dto.response;

import com.example.bankcards.entity.CardStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CardResponse(

        @Schema(description = "Unique card identifier",
                example = "1001",
                accessMode = Schema.AccessMode.READ_ONLY)
        Long id,

        @Schema(description = "Masked card number (shows only last 4 digits for security)",
                example = "**** **** **** 1234",
                pattern = "^\\*{4}\\s\\*{4}\\s\\*{4}\\s\\d{4}$")
        String maskedCardNumber,

        @Schema(description = "Current card status",
                example = "ACTIVE",
                allowableValues = {"ACTIVE", "BLOCKED", "PENDING_BLOCK", "EXPIRED"})
        CardStatus status,

        @Schema(description = "Current card balance",
                example = "1250.75",
                minimum = "0")
        BigDecimal balance,

        @Schema(description = "Card expiration date",
                example = "2028-12-31",
                format = "date")
        LocalDate expirationDate

) {}