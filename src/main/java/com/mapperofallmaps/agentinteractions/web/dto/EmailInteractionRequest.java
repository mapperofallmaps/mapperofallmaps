package com.mapperofallmaps.agentinteractions.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record EmailInteractionRequest(
        @NotNull(message = "occurredAt is required")
        Instant occurredAt,

        String notes,

        @NotBlank(message = "fromAddress is required")
        @Email(message = "fromAddress must be a valid email address")
        String fromAddress,

        @NotBlank(message = "toAddress is required")
        @Email(message = "toAddress must be a valid email address")
        String toAddress,

        String subject
) {
}
