package com.mapperofallmaps.agentinteractions.messaging;

import com.mapperofallmaps.agentinteractions.domain.Agent;
import com.mapperofallmaps.agentinteractions.repository.AgentRepository;
import com.mapperofallmaps.agentinteractions.repository.InteractionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * Keeps the in-memory agent store in sync with events published by an
 * upstream system of record (e.g. a CRM) on the agent-updates topic.
 */
@Component
public class AgentEventListener {

    private static final Logger log = LoggerFactory.getLogger(AgentEventListener.class);

    private final AgentRepository agentRepository;
    private final InteractionRepository interactionRepository;

    public AgentEventListener(AgentRepository agentRepository, InteractionRepository interactionRepository) {
        this.agentRepository = agentRepository;
        this.interactionRepository = interactionRepository;
    }

    @KafkaListener(
            topics = "${app.kafka.topics.agent-updates}",
            containerFactory = "agentKafkaListenerContainerFactory")
    public void onMessage(AgentEventMessage message) {
        if (message.eventType() == null || message.id() == null) {
            log.warn("Discarding malformed agent event: {}", message);
            return;
        }

        switch (message.eventType()) {
            case CREATED, UPDATED -> upsert(message);
            case DELETED -> delete(message.id());
        }
    }

    private void upsert(AgentEventMessage message) {
        Agent agent = agentRepository.findById(message.id()).orElseGet(Agent::new);
        agent.setId(message.id());
        agent.setName(message.name());
        agent.setEmail(message.email());
        agent.setPhoneNumber(message.phoneNumber());
        if (agent.getCreatedAt() == null) {
            agent.setCreatedAt(Instant.now());
        }
        agent.setUpdatedAt(Instant.now());
        agentRepository.save(agent);
        log.info("Applied {} event for agent {}", message.eventType(), message.id());
    }

    private void delete(Long agentId) {
        agentRepository.deleteById(agentId);
        interactionRepository.deleteByAgentId(agentId);
        log.info("Applied DELETED event for agent {}", agentId);
    }
}
