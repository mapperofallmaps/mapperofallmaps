"""Configuration loaded from environment variables (optionally via a .env file)."""

from __future__ import annotations

import os
from dataclasses import dataclass, field

from dotenv import load_dotenv

load_dotenv()


def _parse_account_ids(raw: str) -> list[int]:
    ids = []
    for chunk in raw.split(","):
        chunk = chunk.strip()
        if not chunk:
            continue
        if not chunk.isdigit():
            raise ValueError(
                f"Invalid Dota account id {chunk!r}. Use numeric Steam32 account IDs "
                "(see README for how to look one up)."
            )
        ids.append(int(chunk))
    return ids


@dataclass
class Config:
    account_ids: list[int] = field(default_factory=list)
    poll_interval_seconds: int = 120
    state_file: str = "state.json"
    discord_webhook_url: str | None = None
    slack_webhook_url: str | None = None
    generic_webhook_url: str | None = None
    opendota_api_key: str | None = None
    request_timeout_seconds: float = 15.0

    @classmethod
    def from_env(cls) -> "Config":
        raw_ids = os.environ.get("DOTA_ACCOUNT_IDS", "")
        account_ids = _parse_account_ids(raw_ids)
        if not account_ids:
            raise ValueError(
                "No accounts to track. Set DOTA_ACCOUNT_IDS to a comma-separated list "
                "of Steam32 account IDs."
            )

        return cls(
            account_ids=account_ids,
            poll_interval_seconds=int(os.environ.get("POLL_INTERVAL_SECONDS", "120")),
            state_file=os.environ.get("STATE_FILE", "state.json"),
            discord_webhook_url=os.environ.get("DISCORD_WEBHOOK_URL") or None,
            slack_webhook_url=os.environ.get("SLACK_WEBHOOK_URL") or None,
            generic_webhook_url=os.environ.get("WEBHOOK_URL") or None,
            opendota_api_key=os.environ.get("OPENDOTA_API_KEY") or None,
        )
