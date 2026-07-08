"""Persists the last-seen match id per tracked account across polls/restarts."""

from __future__ import annotations

import json
import os
import tempfile
from threading import Lock


class StateStore:
    def __init__(self, path: str):
        self._path = path
        self._lock = Lock()
        self._data: dict[str, int] = self._load()

    def _load(self) -> dict[str, int]:
        if not os.path.exists(self._path):
            return {}
        with open(self._path, encoding="utf-8") as f:
            return json.load(f)

    def get_last_match_id(self, account_id: int) -> int | None:
        return self._data.get(str(account_id))

    def set_last_match_id(self, account_id: int, match_id: int) -> None:
        with self._lock:
            self._data[str(account_id)] = match_id
            self._save()

    def _save(self) -> None:
        directory = os.path.dirname(os.path.abspath(self._path)) or "."
        fd, tmp_path = tempfile.mkstemp(dir=directory, prefix=".state-", suffix=".tmp")
        try:
            with os.fdopen(fd, "w", encoding="utf-8") as f:
                json.dump(self._data, f, indent=2, sort_keys=True)
            os.replace(tmp_path, self._path)
        except BaseException:
            if os.path.exists(tmp_path):
                os.remove(tmp_path)
            raise
