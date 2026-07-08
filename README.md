# Dota Tracker

Watches one or more Dota 2 players and pushes a notification whenever they finish a
match. Uses the free [OpenDota API](https://docs.opendota.com/) — no Steam API key
required.

## How it works

Every `POLL_INTERVAL_SECONDS` (default 2 minutes), the tracker fetches each tracked
player's recent matches from OpenDota. Any match newer than the last one it saw gets
pushed as a notification (hero, win/loss, KDA, duration, and a link to the match on
opendota.com). On first run for a player it just records their current latest match
as a baseline — it won't replay their whole match history at you.

State (the last-seen match id per player) is persisted to a JSON file (`state.json`
by default), so restarts don't cause duplicate or missed notifications.

## Setup

```bash
pip install -r requirements.txt
cp .env.example .env
```

Edit `.env`:

- `DOTA_ACCOUNT_IDS` — comma-separated **Steam32** account IDs to track. If you have
  a player's name but not their ID, look it up:

  ```bash
  python -m dota_tracker.lookup "player name"
  ```

- Set at least one push destination, or notifications only go to stdout/logs:
  - `DISCORD_WEBHOOK_URL` — a Discord [webhook URL](https://support.discord.com/hc/en-us/articles/228383668)
  - `SLACK_WEBHOOK_URL` — a Slack [incoming webhook URL](https://api.slack.com/messaging/webhooks)
  - `WEBHOOK_URL` — any endpoint that accepts `POST {"message": "..."}` for custom integrations

- Optionally set `OPENDOTA_API_KEY` for higher rate limits.

## Running

Continuous polling loop:

```bash
python -m dota_tracker.main
```

Single check-and-exit (handy for running from an external cron/scheduler instead of
the built-in loop):

```bash
python -m dota_tracker.main --once
```

### Docker

```bash
docker build -t dota-tracker .
docker run --env-file .env -v "$(pwd)/data:/app/data" dota-tracker
```

## Tests

```bash
pip install -r requirements-dev.txt
pytest
```

## Notes

- Rate limits: OpenDota's public API allows ~60 requests/minute without a key.
  Each poll makes roughly 1 request per tracked player, plus one-off requests for
  hero/game-mode names and player profiles (cached after first fetch). Don't set
  `POLL_INTERVAL_SECONDS` too low if you're tracking many players.
- `recentMatches` reflects public match history; if a player's profile is private,
  OpenDota won't have data for them.
