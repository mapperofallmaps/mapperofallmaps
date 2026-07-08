"""CLI helper to find a Steam32 account id from a player's name.

Usage: python -m dota_tracker.lookup <name>
"""

from __future__ import annotations

import sys

import requests

SEARCH_URL = "https://api.opendota.com/api/search"


def search(name: str) -> list[dict]:
    response = requests.get(SEARCH_URL, params={"q": name}, timeout=15)
    response.raise_for_status()
    return response.json()


def main(argv: list[str]) -> int:
    if len(argv) != 2:
        print("Usage: python -m dota_tracker.lookup <player name>", file=sys.stderr)
        return 1

    results = search(argv[1])
    if not results:
        print("No players found.")
        return 0

    for result in results[:10]:
        print(f"{result['account_id']}\t{result.get('personaname', '<unknown>')}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main(sys.argv))
