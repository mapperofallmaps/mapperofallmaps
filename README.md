# Agent Interaction API

Spring Boot REST API for tracking email, phone, and in-person interactions with agents.

## Storage

Agents and interactions are held in an in-memory store (`ConcurrentHashMap`-backed
repositories) — state resets on restart. There is no database.

## Running

```
mvn spring-boot:run
```

The API listens on `http://localhost:8080`.

## REST API

### Agents

| Method | Path              | Description         |
|--------|-------------------|----------------------|
| POST   | `/api/agents`     | Create an agent      |
| GET    | `/api/agents`     | List all agents      |
| GET    | `/api/agents/{id}`| Get an agent          |
| PUT    | `/api/agents/{id}`| Update an agent       |
| DELETE | `/api/agents/{id}`| Delete an agent (and its interactions) |

### Interactions

| Method | Path                                          | Description                     |
|--------|-----------------------------------------------|----------------------------------|
| POST   | `/api/agents/{agentId}/interactions/email`     | Log an email interaction         |
| POST   | `/api/agents/{agentId}/interactions/phone`     | Log a phone interaction          |
| POST   | `/api/agents/{agentId}/interactions/in-person` | Log an in-person interaction     |
| GET    | `/api/agents/{agentId}/interactions?type=`     | List an agent's interactions (optional `type` filter: `EMAIL`, `PHONE`, `IN_PERSON`) |
| GET    | `/api/interactions/{id}`                       | Get a single interaction          |
| DELETE | `/api/interactions/{id}`                       | Delete an interaction             |

## OSRS player status

Checks whether an Old School RuneScape player appears to be online. The default tracked
player is **`shibalsekk`**.

> **How it works — and its limits.** OSRS has no public "is this player online" API; Jagex
> does not expose player presence. The one reliable signal is the official
> [Hiscores](https://secure.runescape.com/m=hiscore_oldschool/index_lite.ws?player=shibalsekk):
> if a player's total experience is increasing, they are actively playing *right now*. So
> "online" here means **the player gained XP within the active window** (default 10 minutes).
> Consequences:
> - The **first** check of a player only records a baseline — it can never report online,
>   because there is nothing earlier to compare against. Check again a minute later.
> - A player who is logged in but not gaining XP (banking, chatting, AFK) reads as offline.
> - Detection resolution is bounded by how often XP is sampled (see the poller below).

A background poller samples the tracked player every 60s so XP-gain detection keeps working
even when nobody calls the API.

### REST API

| Method | Path                                          | Description                                            |
|--------|-----------------------------------------------|--------------------------------------------------------|
| GET    | `/api/osrs/status`                            | Live status for the tracked player (`shibalsekk`)      |
| GET    | `/api/osrs/players/{username}/status`         | Live status for any player (contacts the Hiscores)     |
| GET    | `/api/osrs/players/{username}/status/cached`  | Last computed status without contacting the Hiscores   |
| GET    | `/api/osrs/players/{username}/history`        | Retained XP snapshots for a player, oldest first       |

Example:

```
curl http://localhost:8080/api/osrs/status
```

```json
{
  "username": "shibalsekk",
  "online": true,
  "totalExperience": 123456789,
  "experienceGained": 4200,
  "lastExperienceGainAt": "2026-07-11T07:20:00Z",
  "checkedAt": "2026-07-11T07:20:30Z",
  "note": "Player gained XP within the active window — appears to be online."
}
```

A player not on the Hiscores returns `404`; a Hiscores outage returns `502`.

### Configuration (`app.osrs.*`)

| Key                     | Env var                     | Default                    | Description                                   |
|-------------------------|-----------------------------|----------------------------|-----------------------------------------------|
| `tracked-player`        | `OSRS_TRACKED_PLAYER`       | `shibalsekk`               | Player polled and served at `/api/osrs/status`|
| `active-window`         | `OSRS_ACTIVE_WINDOW`        | `PT10M`                    | How long after an XP gain a player reads online|
| `history-size`          | `OSRS_HISTORY_SIZE`         | `50`                       | Snapshots retained per player                  |
| `poll-enabled`          | `OSRS_POLL_ENABLED`         | `true`                     | Whether the background poller runs             |
| `poll-interval-ms`      | `OSRS_POLL_INTERVAL_MS`     | `60000`                    | Poll cadence for the tracked player            |
| `request-timeout`       | `OSRS_REQUEST_TIMEOUT`      | `PT10S`                    | Per-request Hiscores timeout                   |
| `hiscores-base-url`     | `OSRS_HISCORES_BASE_URL`    | official OSRS lite endpoint | Base URL; the player name is appended          |

## Kafka listeners

Two consumers keep the in-memory store in sync with an upstream system of record:

| Topic                 | Message                                              | Config key                        |
|------------------------|-------------------------------------------------------|------------------------------------|
| `agent-updates`        | `com.mapperofallmaps.agentinteractions.messaging.AgentEventMessage` | `app.kafka.topics.agent-updates` |
| `interaction-updates`  | `com.mapperofallmaps.agentinteractions.messaging.InteractionEventMessage` | `app.kafka.topics.interaction-updates` |

Each message carries an `eventType` of `CREATED`, `UPDATED`, or `DELETED` plus the
full record; the listener upserts or deletes the matching entry in the in-memory
store. Broker location is set via `spring.kafka.bootstrap-servers`
(env var `KAFKA_BOOTSTRAP_SERVERS`, defaults to `localhost:9092`).

Example agent event payload:

```json
{
  "eventType": "UPDATED",
  "id": 42,
  "name": "Jane Doe",
  "email": "jane.doe@example.com",
  "phoneNumber": "555-0100"
}
```
