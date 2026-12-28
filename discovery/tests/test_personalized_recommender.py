import pytest

from app.schemas.models import PersonalizedRecommendationRequest
from app.services.personalized_recommender import rank_personalized_recommendations


def _request(**overrides: object) -> PersonalizedRecommendationRequest:
    values: dict[str, object] = {
        "candidates": [
            {
                "artworkId": "abstract",
                "isPublic": True,
                "category": "Abstract",
                "medium": "Oil",
                "tags": ["blue"],
                "editorialRank": 2,
            },
            {
                "artworkId": "portrait",
                "isPublic": True,
                "category": "Portrait",
                "medium": "Watercolor",
                "tags": ["figure"],
                "editorialRank": 1,
            },
        ],
        "editorialArtworkIds": ["portrait", "abstract"],
        "preferences": {
            "categories": ["abstract"],
            "mediums": ["oil"],
            "tags": ["blue"],
        },
        "behaviorSignals": [
            {
                "artworkId": "liked-reference",
                "action": "save",
                "category": "abstract",
                "medium": "oil",
                "tags": ["blue"],
            }
        ],
        "limit": 12,
    }
    values.update(overrides)
    return PersonalizedRecommendationRequest.model_validate(values)


def test_personalized_ranker_uses_all_available_signals() -> None:
    results = rank_personalized_recommendations(_request())

    assert [item.artwork_id for item in results] == ["abstract", "portrait"]
    assert results[0].score > results[1].score


@pytest.mark.parametrize(
    "missing_signal",
    ["editorial", "attributes", "preferences", "behavior"],
)
def test_personalized_ranker_degrades_when_each_signal_is_missing(
    missing_signal: str,
) -> None:
    overrides: dict[str, object] = {}
    if missing_signal == "editorial":
        overrides["editorialArtworkIds"] = []
        overrides["candidates"] = [
            {**candidate, "editorialRank": None}
            for candidate in _request().model_dump(by_alias=True)["candidates"]
        ]
    elif missing_signal == "attributes":
        overrides["candidates"] = [
            {
                "artworkId": candidate["artworkId"],
                "isPublic": candidate["isPublic"],
                "editorialRank": candidate["editorialRank"],
            }
            for candidate in _request().model_dump(by_alias=True)["candidates"]
        ]
    elif missing_signal == "preferences":
        overrides["preferences"] = None
    else:
        overrides["behaviorSignals"] = []

    results = rank_personalized_recommendations(_request(**overrides))

    assert results
    assert {item.artwork_id for item in results} == {"abstract", "portrait"}


def test_personalized_ranker_excludes_non_public_candidates() -> None:
    request = _request(
        candidates=[
            {"artworkId": "private", "isPublic": False, "editorialRank": 1},
            {"artworkId": "public", "isPublic": True},
        ],
        editorialArtworkIds=["private"],
    )

    results = rank_personalized_recommendations(request)

    assert [item.artwork_id for item in results] == ["public"]


def test_personalized_ranker_does_not_override_explicit_search_sort() -> None:
    request = _request(searchSort="newest")

    results = rank_personalized_recommendations(request)

    assert [item.artwork_id for item in results] == ["abstract", "portrait"]
