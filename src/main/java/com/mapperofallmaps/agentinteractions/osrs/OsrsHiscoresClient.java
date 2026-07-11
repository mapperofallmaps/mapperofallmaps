package com.mapperofallmaps.agentinteractions.osrs;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

/**
 * Reads a player's total experience from the official OSRS Hiscores "lite" endpoint.
 *
 * <p>The endpoint returns CSV, one line per skill/activity. The first line is the
 * {@code Overall} row, formatted {@code rank,level,experience}. A 404 means the player is not
 * ranked on the Hiscores (unknown to us).
 */
@Component
public class OsrsHiscoresClient {

    private static final Logger log = LoggerFactory.getLogger(OsrsHiscoresClient.class);

    private final HttpClient httpClient;
    private final OsrsProperties properties;

    public OsrsHiscoresClient(OsrsProperties properties) {
        this.properties = properties;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(properties.getRequestTimeout())
                .build();
    }

    /**
     * Fetches the player's total experience.
     *
     * @return the total XP, or {@link Optional#empty()} if the player is not on the Hiscores.
     * @throws HiscoresUnavailableException if the Hiscores service cannot be reached or parsed.
     */
    public Optional<Long> fetchOverallExperience(String username) {
        String url = properties.getHiscoresBaseUrl()
                + URLEncoder.encode(username, StandardCharsets.UTF_8);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(properties.getRequestTimeout())
                .header("Accept", "text/plain")
                .GET()
                .build();

        HttpResponse<String> response;
        try {
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new HiscoresUnavailableException("Failed to reach OSRS Hiscores", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new HiscoresUnavailableException("Interrupted while contacting OSRS Hiscores", e);
        }

        int status = response.statusCode();
        if (status == 404) {
            return Optional.empty();
        }
        if (status != 200) {
            throw new HiscoresUnavailableException(
                    "OSRS Hiscores returned unexpected status " + status);
        }
        return parseOverallExperience(response.body());
    }

    private Optional<Long> parseOverallExperience(String body) {
        if (body == null || body.isBlank()) {
            return Optional.empty();
        }
        String firstLine = body.strip().split("\\r?\\n", 2)[0];
        String[] fields = firstLine.split(",");
        if (fields.length < 3) {
            throw new HiscoresUnavailableException(
                    "Unexpected Hiscores overall row: '" + firstLine + "'");
        }
        try {
            long xp = Long.parseLong(fields[2].strip());
            // -1 means the player has no ranked total XP; treat as unknown.
            return xp < 0 ? Optional.empty() : Optional.of(xp);
        } catch (NumberFormatException e) {
            log.warn("Could not parse Hiscores XP from '{}'", firstLine);
            throw new HiscoresUnavailableException(
                    "Could not parse Hiscores XP from '" + firstLine + "'", e);
        }
    }
}
