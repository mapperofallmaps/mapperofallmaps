package com.mapperofallmaps.agentinteractions.web.dto;

import com.mapperofallmaps.agentinteractions.domain.Agent;

import java.time.Instant;

public record AgentResponse(
        Long id,
        String name,
        String email,
        String phoneNumber,
        Instant createdAt,
        Instant updatedAt
) {
    public static AgentResponse from(Agent agent) {
        return new AgentResponse(agent.getId(), agent.getName(), agent.getEmail(),
                agent.getPhoneNumber(), agent.getCreatedAt(), agent.getUpdatedAt());
    }
}
