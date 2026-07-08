package com.mapperofallmaps.agentinteractions.service;

import com.mapperofallmaps.agentinteractions.domain.Agent;
import com.mapperofallmaps.agentinteractions.exception.DuplicateResourceException;
import com.mapperofallmaps.agentinteractions.exception.ResourceNotFoundException;
import com.mapperofallmaps.agentinteractions.repository.AgentRepository;
import com.mapperofallmaps.agentinteractions.repository.InteractionRepository;
import com.mapperofallmaps.agentinteractions.web.dto.AgentRequest;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class AgentService {

    private final AgentRepository agentRepository;
    private final InteractionRepository interactionRepository;

    public AgentService(AgentRepository agentRepository, InteractionRepository interactionRepository) {
        this.agentRepository = agentRepository;
        this.interactionRepository = interactionRepository;
    }

    public Agent create(AgentRequest request) {
        if (agentRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("An agent with email '" + request.email() + "' already exists");
        }
        Agent agent = new Agent(request.name(), request.email(), request.phoneNumber());
        agent.setCreatedAt(Instant.now());
        agent.setUpdatedAt(agent.getCreatedAt());
        return agentRepository.save(agent);
    }

    public Agent getById(Long id) {
        return agentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agent " + id + " not found"));
    }

    public List<Agent> getAll() {
        return agentRepository.findAll();
    }

    public Agent update(Long id, AgentRequest request) {
        Agent agent = getById(id);
        agentRepository.findByEmail(request.email())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException("An agent with email '" + request.email() + "' already exists");
                });
        agent.setName(request.name());
        agent.setEmail(request.email());
        agent.setPhoneNumber(request.phoneNumber());
        agent.setUpdatedAt(Instant.now());
        return agentRepository.save(agent);
    }

    public void delete(Long id) {
        if (!agentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Agent " + id + " not found");
        }
        agentRepository.deleteById(id);
        interactionRepository.deleteByAgentId(id);
    }
}
