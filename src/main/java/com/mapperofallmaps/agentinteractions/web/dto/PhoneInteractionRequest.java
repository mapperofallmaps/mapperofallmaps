package com.mapperofallmaps.agentinteractions.web.dto;

import com.mapperofallmaps.agentinteractions.domain.CallOutcome;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.time.Instant;

public record PhoneInteractionRequest(
        @NotNull(message = "occurredAt is required")
        Instant occurredAt,

        String notes,

        @NotBlank(message = "phoneNumber is required")
        String phoneNumber,

        @PositiveOrZero(message = "durationSeconds must be zero or positive")
        Integer durationSeconds,

        @NotNull(message = "outcome is required")
        CallOutcome outcome
) {
}
