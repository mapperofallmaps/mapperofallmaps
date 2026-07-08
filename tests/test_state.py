import json
import os

from dota_tracker.state import StateStore


def test_get_last_match_id_defaults_to_none(tmp_path):
    store = StateStore(str(tmp_path / "state.json"))
    assert store.get_last_match_id(123) is None


def test_set_and_get_roundtrip(tmp_path):
    path = str(tmp_path / "state.json")
    store = StateStore(path)
    store.set_last_match_id(123, 999)
    assert store.get_last_match_id(123) == 999

    # Persisted to disk in a form a fresh instance can read back.
    reloaded = StateStore(path)
    assert reloaded.get_last_match_id(123) == 999


def test_state_persists_as_json_on_disk(tmp_path):
    path = str(tmp_path / "state.json")
    store = StateStore(path)
    store.set_last_match_id(42, 111)

    with open(path, encoding="utf-8") as f:
        data = json.load(f)
    assert data == {"42": 111}


def test_no_leftover_tmp_files(tmp_path):
    path = str(tmp_path / "state.json")
    store = StateStore(path)
    store.set_last_match_id(1, 2)
    remaining = os.listdir(tmp_path)
    assert remaining == ["state.json"]
