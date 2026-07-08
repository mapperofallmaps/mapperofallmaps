"""Push notifications about newly detected matches to one or more destinations."""

from __future__ import annotations

import logging
from abc import ABC, abstractmethod

import requests

logger = logging.getLogger(__name__)


class Notifier(ABC):
    @abstractmethod
    def send(self, message: str) -> None:
        """Deliver a plain-text message. Implementations should not raise on failure."""


class ConsoleNotifier(Notifier):
    """Always-on fallback notifier that just logs the message."""

    def send(self, message: str) -> None:
        logger.info(message)
        print(message)


class DiscordNotifier(Notifier):
    def __init__(self, webhook_url: str, timeout: float = 10.0):
        self._webhook_url = webhook_url
        self._timeout = timeout

    def send(self, message: str) -> None:
        try:
            response = requests.post(
                self._webhook_url, json={"content": message}, timeout=self._timeout
            )
            response.raise_for_status()
        except requests.RequestException:
            logger.exception("Failed to send Discord notification")


class SlackNotifier(Notifier):
    def __init__(self, webhook_url: str, timeout: float = 10.0):
        self._webhook_url = webhook_url
        self._timeout = timeout

    def send(self, message: str) -> None:
        try:
            response = requests.post(
                self._webhook_url, json={"text": message}, timeout=self._timeout
            )
            response.raise_for_status()
        except requests.RequestException:
            logger.exception("Failed to send Slack notification")


class GenericWebhookNotifier(Notifier):
    """POSTs {"message": ...} to an arbitrary URL, for custom integrations."""

    def __init__(self, url: str, timeout: float = 10.0):
        self._url = url
        self._timeout = timeout

    def send(self, message: str) -> None:
        try:
            response = requests.post(self._url, json={"message": message}, timeout=self._timeout)
            response.raise_for_status()
        except requests.RequestException:
            logger.exception("Failed to send generic webhook notification")


class CompositeNotifier(Notifier):
    """Fans a single message out to multiple notifiers, isolating failures."""

    def __init__(self, notifiers: list[Notifier]):
        self._notifiers = notifiers

    def send(self, message: str) -> None:
        for notifier in self._notifiers:
            try:
                notifier.send(message)
            except Exception:
                logger.exception("Notifier %r raised unexpectedly", notifier)
