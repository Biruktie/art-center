from collections.abc import Iterable

from app.schemas.models import (
    PersonalizedArtworkCandidate,
    PersonalizedRecommendationRequest,
    RecommendationBehaviorSignal,
    ScoredArtwork,
)

_SIGNAL_WEIGHTS = {
    "editorial": 0.3,
    "preferences": 0.35,
    "behavior": 0.35,
}
_BEHAVIOR_STRENGTH = {
    "view": 0.25,
    "like": 0.7,
    "save": 1.0,
    "dismiss": -0.75,
}


def rank_personalized_recommendations(
    request: PersonalizedRecommendationRequest,
) -> list[ScoredArtwork]:
    """Rank public candidates using available curation, attribute, preference, and behavior signals.

    Candidate order is retained as the stable tie-breaker. A non-empty ``search_sort``
    bypasses ranking entirely so an explicit search sort is never overridden.
    """
    candidates = _eligible_candidates(request.candidates)
    if not candidates:
        return []

    if request.search_sort and request.search_sort.strip():
        return _score_in_input_order(candidates[: request.limit])

    editorial_ranks = _editorial_ranks(request, candidates)
    preference_features = _features(
        request.preferences.categories if request.preferences else (),
        request.preferences.mediums if request.preferences else (),
        request.preferences.tags if request.preferences else (),
    )
    behavior_scores = _behavior_scores(request.behavior_signals, candidates)

    available_weights: dict[str, float] = {}
    if editorial_ranks:
        available_weights["editorial"] = _SIGNAL_WEIGHTS["editorial"]
    if preference_features and any(_candidate_features(item) for item in candidates):
        available_weights["preferences"] = _SIGNAL_WEIGHTS["preferences"]
    if request.behavior_signals:
        available_weights["behavior"] = _SIGNAL_WEIGHTS["behavior"]

    if not available_weights:
        return _score_in_input_order(candidates[: request.limit])

    weight_total = sum(available_weights.values())
    scored: list[tuple[int, ScoredArtwork]] = []
    for index, candidate in enumerate(candidates):
        score = 0.0
        editorial_rank = editorial_ranks.get(candidate.artwork_id)
        if editorial_rank is not None:
            score += available_weights.get("editorial", 0.0) * (
                1.0 / editorial_rank
            )

        if "preferences" in available_weights:
            preference_score = _overlap_score(
                _candidate_features(candidate),
                preference_features,
            )
            score += available_weights["preferences"] * preference_score

        if "behavior" in available_weights:
            score += available_weights["behavior"] * behavior_scores.get(
                candidate.artwork_id,
                0.0,
            )

        scored.append(
            (
                index,
                ScoredArtwork(
                    artwork_id=candidate.artwork_id,
                    score=round(score / weight_total, 4),
                ),
            )
        )

    scored.sort(key=lambda item: (-item[1].score, item[0]))
    return [item for _, item in scored[: request.limit]]


def _eligible_candidates(
    candidates: Iterable[PersonalizedArtworkCandidate],
) -> list[PersonalizedArtworkCandidate]:
    eligible: list[PersonalizedArtworkCandidate] = []
    seen: set[str] = set()
    for candidate in candidates:
        if candidate.is_public and candidate.artwork_id not in seen:
            seen.add(candidate.artwork_id)
            eligible.append(candidate)
    return eligible


def _score_in_input_order(
    candidates: list[PersonalizedArtworkCandidate],
) -> list[ScoredArtwork]:
    total = max(len(candidates), 1)
    return [
        ScoredArtwork(
            artwork_id=candidate.artwork_id,
            score=round(1.0 - (index / (total + 1)), 4),
        )
        for index, candidate in enumerate(candidates)
    ]


def _editorial_ranks(
    request: PersonalizedRecommendationRequest,
    candidates: list[PersonalizedArtworkCandidate],
) -> dict[str, int]:
    candidate_ids = {candidate.artwork_id for candidate in candidates}
    ranks: dict[str, int] = {}
    for rank, artwork_id in enumerate(request.editorial_artwork_ids, start=1):
        cleaned = artwork_id.strip()
        if cleaned in candidate_ids:
            ranks.setdefault(cleaned, rank)
    for candidate in candidates:
        if candidate.editorial_rank is not None:
            previous = ranks.get(candidate.artwork_id)
            if previous is None or candidate.editorial_rank < previous:
                ranks[candidate.artwork_id] = candidate.editorial_rank
    return ranks


def _candidate_features(candidate: PersonalizedArtworkCandidate) -> set[tuple[str, str]]:
    return _features(
        (candidate.category,) if candidate.category else (),
        (candidate.medium,) if candidate.medium else (),
        candidate.tags,
    )


def _features(
    categories: Iterable[str],
    mediums: Iterable[str],
    tags: Iterable[str],
) -> set[tuple[str, str]]:
    return {
        (kind, value.strip().casefold())
        for kind, values in (
            ("category", categories),
            ("medium", mediums),
            ("tag", tags),
        )
        for value in values
        if value and value.strip()
    }


def _overlap_score(
    candidate_features: set[tuple[str, str]],
    signal_features: set[tuple[str, str]],
) -> float:
    if not candidate_features or not signal_features:
        return 0.0
    return len(candidate_features & signal_features) / len(signal_features)


def _behavior_scores(
    signals: list[RecommendationBehaviorSignal],
    candidates: list[PersonalizedArtworkCandidate],
) -> dict[str, float]:
    result: dict[str, float] = {}
    for candidate in candidates:
        candidate_features = _candidate_features(candidate)
        positive_score = 0.0
        negative_score = 0.0
        for signal in signals:
            signal_features = _features(
                (signal.category,) if signal.category else (),
                (signal.medium,) if signal.medium else (),
                signal.tags,
            )
            similarity = _overlap_score(candidate_features, signal_features)
            if signal.artwork_id == candidate.artwork_id:
                similarity = 1.0
            contribution = similarity * _BEHAVIOR_STRENGTH[signal.action]
            if contribution >= 0:
                positive_score = max(positive_score, contribution)
            else:
                negative_score = max(negative_score, abs(contribution))
        result[candidate.artwork_id] = max(0.0, positive_score - negative_score)
    return result
