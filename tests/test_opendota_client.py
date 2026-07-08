import requests
import responses

from dota_tracker.opendota_client import OpenDotaClient, OpenDotaError

BASE_URL = "https://api.opendota.com/api"


@responses.activate
def test_get_recent_matches_returns_list():
    responses.add(
        responses.GET,
        f"{BASE_URL}/players/123/recentMatches",
        json=[{"match_id": 1}],
        status=200,
    )
    client = OpenDotaClient()
    assert client.get_recent_matches(123) == [{"match_id": 1}]


@responses.activate
def test_get_heroes_maps_id_to_name():
    responses.add(
        responses.GET,
        f"{BASE_URL}/heroes",
        json=[{"id": 14, "localized_name": "Pudge"}],
        status=200,
    )
    client = OpenDotaClient()
    assert client.get_heroes() == {14: "Pudge"}


@responses.activate
def test_request_failure_raises_opendota_error():
    responses.add(
        responses.GET,
        f"{BASE_URL}/players/123/recentMatches",
        body=requests.ConnectionError("boom"),
    )
    client = OpenDotaClient()
    try:
        client.get_recent_matches(123)
        assert False, "expected OpenDotaError"
    except OpenDotaError:
        pass
