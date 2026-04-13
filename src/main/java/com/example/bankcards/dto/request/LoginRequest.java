package com.example.bankcards.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(

        @NotBlank(message = "Username is required")
        @Schema(description = "Username of the user", example = "JohnyDoeMaster")
        String username,

        @NotBlank(message = "Password is required")
        @Schema(description = "Password of the user", example = "SecurePasSuper11")
        String password
) {}
