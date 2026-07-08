package com.mapperofallmaps.agentinteractions.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.time.Instant;

public record InPersonInteractionRequest(
        @NotNull(message = "occurredAt is required")
        Instant occurredAt,

        String notes,

        @NotBlank(message = "location is required")
        String location,

        @PositiveOrZero(message = "durationMinutes must be zero or positive")
        Integer durationMinutes
) {
}
