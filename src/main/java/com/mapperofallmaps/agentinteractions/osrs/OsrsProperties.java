package com.mapperofallmaps.agentinteractions.osrs;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * Configuration for OSRS player-activity tracking.
 *
 * <p>OSRS exposes no public "is this player online" API, so activity is inferred from the
 * official Hiscores: when a player's total experience increases between checks, they are
 * actively playing. {@code activeWindow} controls how long after the last XP gain a player is
 * still reported as online.
 */
@ConfigurationProperties(prefix = "app.osrs")
public class OsrsProperties {

    /** Base URL of the OSRS Hiscores lite endpoint; the player name is appended as a query param. */
    private String hiscoresBaseUrl =
            "https://secure.runescape.com/m=hiscore_oldschool/index_lite.ws?player=";

    /** Player checked by the background poller and by the default status endpoint. */
    private String trackedPlayer = "shibalsekk";

    /** How long after the most recent XP gain a player is still considered online. */
    private Duration activeWindow = Duration.ofMinutes(10);

    /** Maximum number of snapshots retained per player. */
    private int historySize = 50;

    /** Whether the background poller runs. */
    private boolean pollEnabled = true;

    /** Timeout for a single Hiscores request. */
    private Duration requestTimeout = Duration.ofSeconds(10);

    public String getHiscoresBaseUrl() {
        return hiscoresBaseUrl;
    }

    public void setHiscoresBaseUrl(String hiscoresBaseUrl) {
        this.hiscoresBaseUrl = hiscoresBaseUrl;
    }

    public String getTrackedPlayer() {
        return trackedPlayer;
    }

    public void setTrackedPlayer(String trackedPlayer) {
        this.trackedPlayer = trackedPlayer;
    }

    public Duration getActiveWindow() {
        return activeWindow;
    }

    public void setActiveWindow(Duration activeWindow) {
        this.activeWindow = activeWindow;
    }

    public int getHistorySize() {
        return historySize;
    }

    public void setHistorySize(int historySize) {
        this.historySize = historySize;
    }

    public boolean isPollEnabled() {
        return pollEnabled;
    }

    public void setPollEnabled(boolean pollEnabled) {
        this.pollEnabled = pollEnabled;
    }

    public Duration getRequestTimeout() {
        return requestTimeout;
    }

    public void setRequestTimeout(Duration requestTimeout) {
        this.requestTimeout = requestTimeout;
    }
}
