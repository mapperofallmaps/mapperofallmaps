package com.mapperofallmaps.agentinteractions.messaging;

import com.mapperofallmaps.agentinteractions.domain.CallOutcome;
import com.mapperofallmaps.agentinteractions.domain.Interaction;
import com.mapperofallmaps.agentinteractions.domain.InteractionType;
import com.mapperofallmaps.agentinteractions.repository.InteractionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class InteractionEventListenerTest {

    private InteractionRepository interactionRepository;
    private InteractionEventListener listener;

    @BeforeEach
    void setUp() {
        interactionRepository = new InteractionRepository();
        listener = new InteractionEventListener(interactionRepository);
    }

    @Test
    void createdEventInsertsPhoneInteraction() {
        InteractionEventMessage message = new InteractionEventMessage(EventType.CREATED, 10L, 1L,
                InteractionType.PHONE, Instant.parse("2026-07-01T09:00:00Z"), "Called about renewal",
                null, null, null, "+15550100", 120, CallOutcome.ANSWERED, null, null);

        listener.onMessage(message);

        Interaction interaction = interactionRepository.findById(10L).orElseThrow();
        assertThat(interaction.getType()).isEqualTo(InteractionType.PHONE);
        assertThat(interaction.getCallOutcome()).isEqualTo(CallOutcome.ANSWERED);
        assertThat(interaction.getAgentId()).isEqualTo(1L);
    }

    @Test
    void deletedEventRemovesInteraction() {
        listener.onMessage(new InteractionEventMessage(EventType.CREATED, 11L, 1L, InteractionType.IN_PERSON,
                Instant.now(), null, null, null, null, null, null, null, "Office", 30));

        listener.onMessage(new InteractionEventMessage(EventType.DELETED, 11L, null, null,
                null, null, null, null, null, null, null, null, null, null));

        assertThat(interactionRepository.findById(11L)).isEmpty();
    }

    @Test
    void discardsMessageMissingId() {
        listener.onMessage(new InteractionEventMessage(EventType.CREATED, null, 1L, InteractionType.EMAIL,
                Instant.now(), null, "a@example.com", "b@example.com", "Hi", null, null, null, null, null));

        assertThat(interactionRepository.findAll()).isEmpty();
    }
}
