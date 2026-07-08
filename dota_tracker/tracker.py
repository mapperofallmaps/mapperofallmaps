"""Polls tracked players for newly completed matches and pushes notifications."""

from __future__ import annotations

import logging
import time

from .notifier import Notifier
from .opendota_client import OpenDotaClient, OpenDotaError
from .state import StateStore

logger = logging.getLogger(__name__)

RADIANT_SLOT_CUTOFF = 128


def format_duration(seconds: int) -> str:
    minutes, secs = divmod(int(seconds), 60)
    return f"{minutes}m {secs:02d}s"


def did_player_win(match: dict) -> bool:
    is_radiant = match["player_slot"] < RADIANT_SLOT_CUTOFF
    return is_radiant == match["radiant_win"]


def format_match_message(
    player_name: str,
    match: dict,
    hero_names: dict[int, str],
    game_modes: dict[int, str] | None = None,
) -> str:
    hero = hero_names.get(match.get("hero_id"), f"Hero {match.get('hero_id')}")
    result = "Won" if did_player_win(match) else "Lost"
    kills = match.get("kills", 0)
    deaths = match.get("deaths", 0)
    assists = match.get("assists", 0)
    duration = format_duration(match.get("duration", 0))
    mode = None
    if game_modes:
        mode = game_modes.get(match.get("game_mode"))
    mode_suffix = f" ({mode})" if mode else ""
    match_id = match["match_id"]
    return (
        f"**{player_name}** just finished a match{mode_suffix} — {result} as {hero} "
        f"({kills}/{deaths}/{assists}), {duration}. "
        f"https://www.opendota.com/matches/{match_id}"
    )


class Tracker:
    def __init__(
        self,
        client: OpenDotaClient,
        state: StateStore,
        notifier: Notifier,
        account_ids: list[int],
    ):
        self._client = client
        self._state = state
        self._notifier = notifier
        self._account_ids = account_ids
        self._hero_names: dict[int, str] = {}
        self._game_modes: dict[int, str] = {}
        self._player_names: dict[int, str] = {}

    def _load_constants(self) -> None:
        if not self._hero_names:
            try:
                self._hero_names = self._client.get_heroes()
            except OpenDotaError:
                logger.exception("Failed to load hero constants; hero names will show as IDs")
        if not self._game_modes:
            try:
                self._game_modes = self._client.get_game_modes()
            except OpenDotaError:
                logger.exception("Failed to load game mode constants")

    def _player_name(self, account_id: int) -> str:
        if account_id in self._player_names:
            return self._player_names[account_id]
        name = str(account_id)
        try:
            profile = self._client.get_player(account_id)
            name = profile.get("profile", {}).get("personaname") or name
        except OpenDotaError:
            logger.exception("Failed to fetch profile for account %s", account_id)
        self._player_names[account_id] = name
        return name

    def poll_once(self) -> int:
        """Check every tracked account once. Returns the number of notifications sent."""
        self._load_constants()
        sent = 0
        for account_id in self._account_ids:
            sent += self._poll_account(account_id)
        return sent

    def _poll_account(self, account_id: int) -> int:
        try:
            matches = self._client.get_recent_matches(account_id)
        except OpenDotaError:
            logger.exception("Failed to fetch recent matches for account %s", account_id)
            return 0

        if not matches:
            return 0

        matches = sorted(matches, key=lambda m: m["match_id"])
        last_seen = self._state.get_last_match_id(account_id)

        if last_seen is None:
            # First time seeing this account: establish a baseline without notifying,
            # so we don't spam the whole match history on startup.
            self._state.set_last_match_id(account_id, matches[-1]["match_id"])
            logger.info(
                "Established baseline for account %s at match %s",
                account_id,
                matches[-1]["match_id"],
            )
            return 0

        new_matches = [m for m in matches if m["match_id"] > last_seen]
        if not new_matches:
            return 0

        player_name = self._player_name(account_id)
        for match in new_matches:
            message = format_match_message(player_name, match, self._hero_names, self._game_modes)
            self._notifier.send(message)

        self._state.set_last_match_id(account_id, new_matches[-1]["match_id"])
        return len(new_matches)

    def run_forever(self, poll_interval_seconds: int) -> None:
        logger.info(
            "Starting Dota match tracker for accounts %s (polling every %ss)",
            self._account_ids,
            poll_interval_seconds,
        )
        while True:
            try:
                self.poll_once()
            except Exception:
                logger.exception("Unexpected error during poll")
            time.sleep(poll_interval_seconds)
