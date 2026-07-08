"""Entrypoint: python -m dota_tracker.main [--once]"""

from __future__ import annotations

import logging
import sys

from .config import Config
from .notifier import (
    CompositeNotifier,
    ConsoleNotifier,
    DiscordNotifier,
    GenericWebhookNotifier,
    Notifier,
    SlackNotifier,
)
from .opendota_client import OpenDotaClient
from .state import StateStore
from .tracker import Tracker


def build_notifier(config: Config) -> Notifier:
    notifiers: list[Notifier] = [ConsoleNotifier()]
    if config.discord_webhook_url:
        notifiers.append(DiscordNotifier(config.discord_webhook_url))
    if config.slack_webhook_url:
        notifiers.append(SlackNotifier(config.slack_webhook_url))
    if config.generic_webhook_url:
        notifiers.append(GenericWebhookNotifier(config.generic_webhook_url))
    return CompositeNotifier(notifiers)


def main(argv: list[str]) -> int:
    logging.basicConfig(level=logging.INFO, format="%(asctime)s %(levelname)s %(message)s")

    config = Config.from_env()
    client = OpenDotaClient(api_key=config.opendota_api_key, timeout=config.request_timeout_seconds)
    state = StateStore(config.state_file)
    notifier = build_notifier(config)
    tracker = Tracker(client, state, notifier, config.account_ids)

    if "--once" in argv:
        tracker.poll_once()
        return 0

    tracker.run_forever(config.poll_interval_seconds)
    return 0


if __name__ == "__main__":
    raise SystemExit(main(sys.argv[1:]))
