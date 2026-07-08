from unittest.mock import MagicMock

import pytest

from dota_tracker.tracker import Tracker, did_player_win, format_duration, format_match_message


def make_match(match_id, player_slot=0, radiant_win=True, hero_id=14, kills=5, deaths=2, assists=10, duration=1800, game_mode=22):
    return {
        "match_id": match_id,
        "player_slot": player_slot,
        "radiant_win": radiant_win,
        "hero_id": hero_id,
        "kills": kills,
        "deaths": deaths,
        "assists": assists,
        "duration": duration,
        "game_mode": game_mode,
    }


def test_format_duration():
    assert format_duration(90) == "1m 30s"
    assert format_duration(3600) == "60m 00s"


def test_did_player_win_radiant():
    match = make_match(1, player_slot=0, radiant_win=True)
    assert did_player_win(match) is True


def test_did_player_win_dire():
    match = make_match(1, player_slot=129, radiant_win=True)
    assert did_player_win(match) is False


def test_format_match_message_includes_key_fields():
    match = make_match(123456, hero_id=14)
    message = format_match_message("Alice", match, {14: "Pudge"}, {22: "Ranked All Pick"})
    assert "Alice" in message
    assert "Pudge" in message
    assert "Won" in message
    assert "5/2/10" in message
    assert "123456" in message
    assert "Ranked All Pick" in message


@pytest.fixture
def tracker_deps():
    client = MagicMock()
    client.get_heroes.return_value = {14: "Pudge"}
    client.get_game_modes.return_value = {22: "Ranked All Pick"}
    client.get_player.return_value = {"profile": {"personaname": "Alice"}}
    state = MagicMock()
    notifier = MagicMock()
    return client, state, notifier


def test_first_poll_establishes_baseline_without_notifying(tracker_deps):
    client, state, notifier = tracker_deps
    state.get_last_match_id.return_value = None
    client.get_recent_matches.return_value = [make_match(100), make_match(101)]

    tracker = Tracker(client, state, notifier, [111])
    sent = tracker.poll_once()

    assert sent == 0
    notifier.send.assert_not_called()
    state.set_last_match_id.assert_called_once_with(111, 101)


def test_poll_notifies_only_new_matches(tracker_deps):
    client, state, notifier = tracker_deps
    state.get_last_match_id.return_value = 100
    client.get_recent_matches.return_value = [make_match(100), make_match(101), make_match(102)]

    tracker = Tracker(client, state, notifier, [111])
    sent = tracker.poll_once()

    assert sent == 2
    assert notifier.send.call_count == 2
    state.set_last_match_id.assert_called_once_with(111, 102)


def test_poll_no_new_matches_sends_nothing(tracker_deps):
    client, state, notifier = tracker_deps
    state.get_last_match_id.return_value = 102
    client.get_recent_matches.return_value = [make_match(100), make_match(101), make_match(102)]

    tracker = Tracker(client, state, notifier, [111])
    sent = tracker.poll_once()

    assert sent == 0
    notifier.send.assert_not_called()
    state.set_last_match_id.assert_not_called()


def test_poll_empty_matches_is_noop(tracker_deps):
    client, state, notifier = tracker_deps
    client.get_recent_matches.return_value = []

    tracker = Tracker(client, state, notifier, [111])
    sent = tracker.poll_once()

    assert sent == 0
    state.set_last_match_id.assert_not_called()


def test_poll_handles_multiple_accounts_independently(tracker_deps):
    client, state, notifier = tracker_deps

    def last_match_id(account_id):
        return {111: 100, 222: None}[account_id]

    state.get_last_match_id.side_effect = last_match_id

    def recent_matches(account_id):
        return {
            111: [make_match(100), make_match(101)],
            222: [make_match(500)],
        }[account_id]

    client.get_recent_matches.side_effect = recent_matches

    tracker = Tracker(client, state, notifier, [111, 222])
    sent = tracker.poll_once()

    # Account 111 has one new match; account 222 is establishing its baseline.
    assert sent == 1
    assert notifier.send.call_count == 1
