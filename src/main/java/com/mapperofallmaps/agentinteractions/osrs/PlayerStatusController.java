package com.mapperofallmaps.agentinteractions.osrs;

import com.mapperofallmaps.agentinteractions.exception.ResourceNotFoundException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Endpoints for checking whether an OSRS player appears to be online.
 *
 * <p>Online status is inferred from XP gains on the official Hiscores — see
 * {@link PlayerStatusService}. There is no way to observe true presence.
 */
@RestController
@RequestMapping("/api/osrs")
public class PlayerStatusController {

    private final PlayerStatusService statusService;
    private final OsrsProperties properties;

    public PlayerStatusController(PlayerStatusService statusService, OsrsProperties properties) {
        this.statusService = statusService;
        this.properties = properties;
    }

    /** Live status for the default tracked player ({@code shibalsekk}). */
    @GetMapping("/status")
    public PlayerStatus defaultStatus() {
        return statusService.check(properties.getTrackedPlayer());
    }

    /** Live status for an arbitrary player; contacts the Hiscores on every call. */
    @GetMapping("/players/{username}/status")
    public PlayerStatus status(@PathVariable String username) {
        return statusService.check(username);
    }

    /** Last computed status without contacting the Hiscores. */
    @GetMapping("/players/{username}/status/cached")
    public PlayerStatus cachedStatus(@PathVariable String username) {
        return statusService.lastKnownStatus(username)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No status has been recorded yet for '" + username + "'"));
    }

    /** Retained XP snapshot history for a player, oldest first. */
    @GetMapping("/players/{username}/history")
    public List<PlayerSnapshot> history(@PathVariable String username) {
        return statusService.history(username);
    }
}
