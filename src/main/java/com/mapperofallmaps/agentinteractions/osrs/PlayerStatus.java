package com.mapperofallmaps.agentinteractions.osrs;

import java.time.Instant;

/**
 * Best-effort online status for a player.
 *
 * @param username               the player's name, as looked up
 * @param online                 true if the player gained XP within the configured active window
 * @param totalExperience        the player's current total XP
 * @param experienceGained       XP gained since the previous check ({@code null} on the first check)
 * @param lastExperienceGainAt   when XP was last observed increasing ({@code null} if never yet)
 * @param checkedAt              when this status was computed
 * @param note                   human-readable explanation of how the status was derived
 */
public record PlayerStatus(
        String username,
        boolean online,
        long totalExperience,
        Long experienceGained,
        Instant lastExperienceGainAt,
        Instant checkedAt,
        String note
) {
}
