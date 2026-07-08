package com.mapperofallmaps.agentinteractions.repository;

import com.mapperofallmaps.agentinteractions.domain.Agent;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * In-memory store for agents. Not persisted across restarts; state lives
 * only for the lifetime of the application process.
 */
@Repository
public class AgentRepository {

    private final Map<Long, Agent> store = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(0);

    public Agent save(Agent agent) {
        if (agent.getId() == null) {
            agent.setId(idSequence.incrementAndGet());
        }
        store.put(agent.getId(), agent);
        return agent;
    }

    public Optional<Agent> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    public boolean existsById(Long id) {
        return store.containsKey(id);
    }

    public List<Agent> findAll() {
        return List.copyOf(store.values());
    }

    public boolean existsByEmail(String email) {
        return findByEmail(email).isPresent();
    }

    public Optional<Agent> findByEmail(String email) {
        return store.values().stream()
                .filter(agent -> agent.getEmail().equalsIgnoreCase(email))
                .findFirst();
    }

    public void deleteById(Long id) {
        store.remove(id);
    }
}
