package com.mapperofallmaps.agentinteractions.messaging;

/**
 * Message consumed from the agent-updates Kafka topic to keep the
 * in-memory agent store in sync with an upstream system of record.
 */
public record AgentEventMessage(
        EventType eventType,
        Long id,
        String name,
        String email,
        String phoneNumber
) {
}
