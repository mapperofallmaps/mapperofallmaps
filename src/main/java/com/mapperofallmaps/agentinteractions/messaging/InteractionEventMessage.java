package com.mapperofallmaps.agentinteractions.messaging;

import com.mapperofallmaps.agentinteractions.domain.CallOutcome;
import com.mapperofallmaps.agentinteractions.domain.InteractionType;

import java.time.Instant;

/**
 * Message consumed from the interaction-updates Kafka topic to keep the
 * in-memory interaction store in sync with an upstream system of record.
 */
public record InteractionEventMessage(
        EventType eventType,
        Long id,
        Long agentId,
        InteractionType type,
        Instant occurredAt,
        String notes,
        String fromAddress,
        String toAddress,
        String subject,
        String phoneNumber,
        Integer durationSeconds,
        CallOutcome callOutcome,
        String location,
        Integer durationMinutes
) {
}
