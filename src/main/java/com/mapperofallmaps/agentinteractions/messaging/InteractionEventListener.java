package com.mapperofallmaps.agentinteractions.messaging;

import com.mapperofallmaps.agentinteractions.domain.Interaction;
import com.mapperofallmaps.agentinteractions.repository.InteractionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * Keeps the in-memory interaction store in sync with events published by
 * an upstream system of record on the interaction-updates topic.
 */
@Component
public class InteractionEventListener {

    private static final Logger log = LoggerFactory.getLogger(InteractionEventListener.class);

    private final InteractionRepository interactionRepository;

    public InteractionEventListener(InteractionRepository interactionRepository) {
        this.interactionRepository = interactionRepository;
    }

    @KafkaListener(
            topics = "${app.kafka.topics.interaction-updates}",
            containerFactory = "interactionKafkaListenerContainerFactory")
    public void onMessage(InteractionEventMessage message) {
        if (message.eventType() == null || message.id() == null) {
            log.warn("Discarding malformed interaction event: {}", message);
            return;
        }

        switch (message.eventType()) {
            case CREATED, UPDATED -> upsert(message);
            case DELETED -> delete(message.id());
        }
    }

    private void upsert(InteractionEventMessage message) {
        Interaction interaction = interactionRepository.findById(message.id()).orElseGet(Interaction::new);
        interaction.setId(message.id());
        interaction.setAgentId(message.agentId());
        interaction.setType(message.type());
        interaction.setOccurredAt(message.occurredAt());
        interaction.setNotes(message.notes());
        interaction.setFromAddress(message.fromAddress());
        interaction.setToAddress(message.toAddress());
        interaction.setSubject(message.subject());
        interaction.setPhoneNumber(message.phoneNumber());
        interaction.setDurationSeconds(message.durationSeconds());
        interaction.setCallOutcome(message.callOutcome());
        interaction.setLocation(message.location());
        interaction.setDurationMinutes(message.durationMinutes());
        if (interaction.getCreatedAt() == null) {
            interaction.setCreatedAt(Instant.now());
        }
        interaction.setUpdatedAt(Instant.now());
        interactionRepository.save(interaction);
        log.info("Applied {} event for interaction {}", message.eventType(), message.id());
    }

    private void delete(Long interactionId) {
        interactionRepository.deleteById(interactionId);
        log.info("Applied DELETED event for interaction {}", interactionId);
    }
}
