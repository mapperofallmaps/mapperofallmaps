package com.mapperofallmaps.agentinteractions.service;

import com.mapperofallmaps.agentinteractions.domain.Agent;
import com.mapperofallmaps.agentinteractions.domain.Interaction;
import com.mapperofallmaps.agentinteractions.domain.InteractionType;
import com.mapperofallmaps.agentinteractions.exception.ResourceNotFoundException;
import com.mapperofallmaps.agentinteractions.repository.InteractionRepository;
import com.mapperofallmaps.agentinteractions.web.dto.EmailInteractionRequest;
import com.mapperofallmaps.agentinteractions.web.dto.InPersonInteractionRequest;
import com.mapperofallmaps.agentinteractions.web.dto.PhoneInteractionRequest;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class InteractionService {

    private final InteractionRepository interactionRepository;
    private final AgentService agentService;

    public InteractionService(InteractionRepository interactionRepository, AgentService agentService) {
        this.interactionRepository = interactionRepository;
        this.agentService = agentService;
    }

    public Interaction logEmail(Long agentId, EmailInteractionRequest request) {
        Agent agent = agentService.getById(agentId);
        Interaction interaction = Interaction.email(agent.getId(), request.occurredAt(), request.notes(),
                request.fromAddress(), request.toAddress(), request.subject());
        return save(interaction);
    }

    public Interaction logPhone(Long agentId, PhoneInteractionRequest request) {
        Agent agent = agentService.getById(agentId);
        Interaction interaction = Interaction.phone(agent.getId(), request.occurredAt(), request.notes(),
                request.phoneNumber(), request.durationSeconds(), request.outcome());
        return save(interaction);
    }

    public Interaction logInPerson(Long agentId, InPersonInteractionRequest request) {
        Agent agent = agentService.getById(agentId);
        Interaction interaction = Interaction.inPerson(agent.getId(), request.occurredAt(), request.notes(),
                request.location(), request.durationMinutes());
        return save(interaction);
    }

    private Interaction save(Interaction interaction) {
        Instant now = Instant.now();
        interaction.setCreatedAt(now);
        interaction.setUpdatedAt(now);
        return interactionRepository.save(interaction);
    }

    public Interaction getById(Long id) {
        return interactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Interaction " + id + " not found"));
    }

    public List<Interaction> getForAgent(Long agentId, InteractionType type) {
        agentService.getById(agentId);
        if (type == null) {
            return interactionRepository.findByAgentId(agentId);
        }
        return interactionRepository.findByAgentIdAndType(agentId, type);
    }

    public void delete(Long id) {
        if (!interactionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Interaction " + id + " not found");
        }
        interactionRepository.deleteById(id);
    }
}
