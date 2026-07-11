package com.mapperofallmaps.agentinteractions.osrs;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Periodically polls the configured tracked player (default {@code shibalsekk}) so that XP-gain
 * detection keeps working even when nobody hits the API. Failures are logged and swallowed so a
 * transient Hiscores outage does not kill the scheduler.
 */
@Component
public class PlayerActivityPoller {

    private static final Logger log = LoggerFactory.getLogger(PlayerActivityPoller.class);

    private final PlayerStatusService statusService;
    private final OsrsProperties properties;

    public PlayerActivityPoller(PlayerStatusService statusService, OsrsProperties properties) {
        this.statusService = statusService;
        this.properties = properties;
    }

    @Scheduled(fixedDelayString = "${app.osrs.poll-interval-ms:60000}",
            initialDelayString = "${app.osrs.poll-initial-delay-ms:5000}")
    public void poll() {
        if (!properties.isPollEnabled()) {
            return;
        }
        String player = properties.getTrackedPlayer();
        try {
            PlayerStatus status = statusService.check(player);
            log.debug("Polled {} — online={}, totalXp={}, gained={}",
                    player, status.online(), status.totalExperience(), status.experienceGained());
        } catch (RuntimeException e) {
            log.warn("Failed to poll OSRS status for {}: {}", player, e.getMessage());
        }
    }
}
