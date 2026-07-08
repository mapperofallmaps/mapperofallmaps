package com.mapperofallmaps.agentinteractions.repository;

import com.mapperofallmaps.agentinteractions.domain.Interaction;
import com.mapperofallmaps.agentinteractions.domain.InteractionType;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * In-memory store for interactions. Not persisted across restarts; state
 * lives only for the lifetime of the application process.
 */
@Repository
public class InteractionRepository {

    private final Map<Long, Interaction> store = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(0);

    public Interaction save(Interaction interaction) {
        if (interaction.getId() == null) {
            interaction.setId(idSequence.incrementAndGet());
        }
        store.put(interaction.getId(), interaction);
        return interaction;
    }

    public Optional<Interaction> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    public boolean existsById(Long id) {
        return store.containsKey(id);
    }

    public List<Interaction> findAll() {
        return List.copyOf(store.values());
    }

    public List<Interaction> findByAgentId(Long agentId) {
        return store.values().stream()
                .filter(interaction -> interaction.getAgentId().equals(agentId))
                .toList();
    }

    public List<Interaction> findByAgentIdAndType(Long agentId, InteractionType type) {
        return store.values().stream()
                .filter(interaction -> interaction.getAgentId().equals(agentId) && interaction.getType() == type)
                .toList();
    }

    public void deleteById(Long id) {
        store.remove(id);
    }

    public void deleteByAgentId(Long agentId) {
        store.values().removeIf(interaction -> interaction.getAgentId().equals(agentId));
    }
}
