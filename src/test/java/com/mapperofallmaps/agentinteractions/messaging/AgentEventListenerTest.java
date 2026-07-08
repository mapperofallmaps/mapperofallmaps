package com.mapperofallmaps.agentinteractions.messaging;

import com.mapperofallmaps.agentinteractions.domain.Agent;
import com.mapperofallmaps.agentinteractions.repository.AgentRepository;
import com.mapperofallmaps.agentinteractions.repository.InteractionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AgentEventListenerTest {

    private AgentRepository agentRepository;
    private InteractionRepository interactionRepository;
    private AgentEventListener listener;

    @BeforeEach
    void setUp() {
        agentRepository = new AgentRepository();
        interactionRepository = new InteractionRepository();
        listener = new AgentEventListener(agentRepository, interactionRepository);
    }

    @Test
    void createdEventInsertsAgentIntoStore() {
        AgentEventMessage message = new AgentEventMessage(EventType.CREATED, 42L, "Kafka Agent",
                "kafka.agent@example.com", "555-0200");

        listener.onMessage(message);

        Agent agent = agentRepository.findById(42L).orElseThrow();
        assertThat(agent.getName()).isEqualTo("Kafka Agent");
        assertThat(agent.getEmail()).isEqualTo("kafka.agent@example.com");
    }

    @Test
    void updatedEventOverwritesExistingAgent() {
        listener.onMessage(new AgentEventMessage(EventType.CREATED, 7L, "Original", "orig@example.com", null));

        listener.onMessage(new AgentEventMessage(EventType.UPDATED, 7L, "Renamed", "renamed@example.com", "555-0300"));

        Agent agent = agentRepository.findById(7L).orElseThrow();
        assertThat(agent.getName()).isEqualTo("Renamed");
        assertThat(agent.getEmail()).isEqualTo("renamed@example.com");
    }

    @Test
    void deletedEventRemovesAgentAndItsInteractions() {
        listener.onMessage(new AgentEventMessage(EventType.CREATED, 3L, "Agent", "agent@example.com", null));
        interactionRepository.save(
                com.mapperofallmaps.agentinteractions.domain.Interaction.inPerson(3L, java.time.Instant.now(),
                        null, "Somewhere", 10));

        listener.onMessage(new AgentEventMessage(EventType.DELETED, 3L, null, null, null));

        assertThat(agentRepository.findById(3L)).isEmpty();
        assertThat(interactionRepository.findByAgentId(3L)).isEmpty();
    }

    @Test
    void discardsMessageMissingId() {
        listener.onMessage(new AgentEventMessage(EventType.CREATED, null, "No Id", "noid@example.com", null));

        assertThat(agentRepository.findAll()).isEmpty();
    }
}
