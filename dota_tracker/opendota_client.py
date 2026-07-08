"""Thin client around the public OpenDota API (https://docs.opendota.com/)."""

from __future__ import annotations

import logging
from typing import Any

import requests

logger = logging.getLogger(__name__)

BASE_URL = "https://api.opendota.com/api"


class OpenDotaError(RuntimeError):
    """Raised when the OpenDota API cannot be reached or returns an error."""


class OpenDotaClient:
    def __init__(self, api_key: str | None = None, timeout: float = 15.0, session: requests.Session | None = None):
        self._api_key = api_key
        self._timeout = timeout
        self._session = session or requests.Session()

    def _get(self, path: str, params: dict[str, Any] | None = None) -> Any:
        params = dict(params or {})
        if self._api_key:
            params["api_key"] = self._api_key
        url = f"{BASE_URL}{path}"
        try:
            response = self._session.get(url, params=params, timeout=self._timeout)
            response.raise_for_status()
        except requests.RequestException as exc:
            raise OpenDotaError(f"Request to {url} failed: {exc}") from exc
        return response.json()

    def get_recent_matches(self, account_id: int) -> list[dict[str, Any]]:
        """Return the player's most recent matches, newest last-played info per match."""
        result = self._get(f"/players/{account_id}/recentMatches")
        return result or []

    def get_player(self, account_id: int) -> dict[str, Any]:
        return self._get(f"/players/{account_id}") or {}

    def get_heroes(self) -> dict[int, str]:
        """Return a mapping of hero_id -> localized hero name."""
        heroes = self._get("/heroes")
        return {hero["id"]: hero["localized_name"] for hero in heroes}

    def get_game_modes(self) -> dict[int, str]:
        """Return a mapping of game_mode id -> display name, from OpenDota constants."""
        modes = self._get("/constants/game_mode")
        result = {}
        for key, value in modes.items():
            try:
                mode_id = int(key)
            except ValueError:
                continue
            name = value.get("name", "") if isinstance(value, dict) else ""
            display = name.replace("game_mode_", "").replace("_", " ").title() if name else f"Mode {mode_id}"
            result[mode_id] = display
        return result
