package com.mapperofallmaps.agentinteractions.osrs;

import com.mapperofallmaps.agentinteractions.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tracks players' total experience over time and infers online status from XP gains.
 *
 * <p>Because OSRS has no public presence API, "online" here means: the player's total XP was
 * observed increasing within the configured active window. The very first check of a player can
 * never report online, because there is no earlier snapshot to compare against — it only
 * establishes a baseline.
 */
@Service
public class PlayerStatusService {

    private final OsrsHiscoresClient hiscoresClient;
    private final OsrsProperties properties;
    private final Map<String, PlayerTracker> trackers = new ConcurrentHashMap<>();

    public PlayerStatusService(OsrsHiscoresClient hiscoresClient, OsrsProperties properties) {
        this.hiscoresClient = hiscoresClient;
        this.properties = properties;
    }

    /**
     * Fetches the player's current XP, records it, and returns their status.
     *
     * @throws ResourceNotFoundException if the player is not on the OSRS Hiscores.
     */
    public PlayerStatus check(String username) {
        String key = normalize(username);
        long xp = hiscoresClient.fetchOverallExperience(username)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Player '" + username + "' was not found on the OSRS Hiscores"));

        PlayerTracker tracker = trackers.computeIfAbsent(key, k -> new PlayerTracker(username));
        return tracker.record(xp, Instant.now(), properties);
    }

    /** Returns the last computed status for a player without contacting the Hiscores. */
    public Optional<PlayerStatus> lastKnownStatus(String username) {
        PlayerTracker tracker = trackers.get(normalize(username));
        return tracker == null ? Optional.empty() : tracker.currentStatus(Instant.now(), properties);
    }

    /** Returns the retained snapshot history for a player, oldest first. */
    public List<PlayerSnapshot> history(String username) {
        PlayerTracker tracker = trackers.get(normalize(username));
        return tracker == null ? List.of() : tracker.snapshots();
    }

    private static String normalize(String username) {
        return username.strip().toLowerCase(Locale.ROOT);
    }

    /** Per-player mutable state; all mutation is synchronized on the instance. */
    private static final class PlayerTracker {
        private final String username;
        private final Deque<PlayerSnapshot> snapshots = new ArrayDeque<>();
        private Long lastExperience;
        private Long lastGained;
        private Instant lastGainAt;
        private Instant lastCheckedAt;

        private PlayerTracker(String username) {
            this.username = username;
        }

        synchronized PlayerStatus record(long xp, Instant now, OsrsProperties properties) {
            if (lastExperience == null) {
                lastGained = null;
            } else {
                long delta = xp - lastExperience;
                lastGained = delta;
                if (delta > 0) {
                    lastGainAt = now;
                }
            }
            lastExperience = xp;
            lastCheckedAt = now;

            snapshots.addLast(new PlayerSnapshot(xp, now));
            while (snapshots.size() > properties.getHistorySize()) {
                snapshots.removeFirst();
            }
            return toStatus(now, properties);
        }

        synchronized Optional<PlayerStatus> currentStatus(Instant now, OsrsProperties properties) {
            return lastExperience == null ? Optional.empty() : Optional.of(toStatus(now, properties));
        }

        synchronized List<PlayerSnapshot> snapshots() {
            return List.copyOf(snapshots);
        }

        private PlayerStatus toStatus(Instant now, OsrsProperties properties) {
            boolean online = lastGainAt != null
                    && Duration.between(lastGainAt, now).compareTo(properties.getActiveWindow()) <= 0;
            return new PlayerStatus(
                    username,
                    online,
                    lastExperience,
                    lastGained,
                    lastGainAt,
                    lastCheckedAt,
                    describe(online));
        }

        private String describe(boolean online) {
            if (online) {
                return "Player gained XP within the active window — appears to be online.";
            }
            if (lastGained == null) {
                return "Baseline recorded. Online status needs at least one more check to compare XP.";
            }
            if (lastGainAt == null) {
                return "No XP gain has been observed yet — player appears offline or idle.";
            }
            return "No recent XP gain — player appears offline or idle.";
        }
    }
}
