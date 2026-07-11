package com.mapperofallmaps.agentinteractions.osrs;

import java.time.Instant;

/** A single observation of a player's total experience at a point in time. */
public record PlayerSnapshot(long totalExperience, Instant observedAt) {
}
