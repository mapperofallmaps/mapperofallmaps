package com.mapperofallmaps.agentinteractions.web.dto;

import com.mapperofallmaps.agentinteractions.domain.CallOutcome;
import com.mapperofallmaps.agentinteractions.domain.Interaction;
import com.mapperofallmaps.agentinteractions.domain.InteractionType;

import java.time.Instant;

public record InteractionResponse(
        Long id,
        Long agentId,
        InteractionType type,
        Instant occurredAt,
        String notes,
        Instant createdAt,
        String fromAddress,
        String toAddress,
        String subject,
        String phoneNumber,
        Integer durationSeconds,
        CallOutcome callOutcome,
        String location,
        Integer durationMinutes
) {
    public static InteractionResponse from(Interaction interaction) {
        return new InteractionResponse(
                interaction.getId(),
                interaction.getAgentId(),
                interaction.getType(),
                interaction.getOccurredAt(),
                interaction.getNotes(),
                interaction.getCreatedAt(),
                interaction.getFromAddress(),
                interaction.getToAddress(),
                interaction.getSubject(),
                interaction.getPhoneNumber(),
                interaction.getDurationSeconds(),
                interaction.getCallOutcome(),
                interaction.getLocation(),
                interaction.getDurationMinutes()
        );
    }
}
