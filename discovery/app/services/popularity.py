import math
from collections import defaultdict
from datetime import datetime, timedelta, timezone
from typing import Iterable

from app.core.config import get_settings
from app.schemas.models import (
    EngagementCandidate,
    EngagementEvent,
    EngagementScoringRequest,
    ScoredArtwork,
)

TRENDING_WINDOW_HOURS = 168.0
TRENDING_HALF_LIFE_HOURS = 48.0
POPULARITY_WINDOW_DAYS = 30.0

SIGNAL_WEIGHTS = {
    "view": 1.0,
    "favorite": 3.0,
    "save": 4.0,
    "follow": 5.0,
    "inquiry": 6.0,
    "exhibition_interest": 7.0,
}
MAX_EVENTS_PER_ACTOR_ENTITY = 3
BOT_WEIGHT = 0.1

ACTION_ALIASES = {
    "like": "favorite",
    "liked": "favorite",
    "favourite": "favorite",
    "favorites": "favorite",
    "saves": "save",
    "bookmark": "save",
    "followed": "follow",
    "follows": "follow",
    "inquire": "inquiry",
    "inquiries": "inquiry",
    "exhibition-interest": "exhibition_interest",
    "exhibitioninterest": "exhibition_interest",
    "exhibition_interest": "exhibition_interest",
}


def _utc(value: datetime | None) -> datetime | None:
    if value is None:
        return None
    if value.tzinfo is None:
        return value.replace(tzinfo=timezone.utc)
    return value.astimezone(timezone.utc)


def _normal_action(event: EngagementEvent) -> str | None:
    raw = event.action or event.event_type or event.type or event.kind
    if not raw:
        return None
    cleaned = str(raw).strip().lower().replace("-", "_").replace(" ", "_")
    if cleaned in ACTION_ALIASES:
        cleaned = ACTION_ALIASES[cleaned]
    return cleaned if cleaned in SIGNAL_WEIGHTS else None


def _discoverable(candidate: EngagementCandidate) -> bool:
    return (
        candidate.is_discoverable
        and (candidate.discoverable is None or candidate.discoverable)
        and (candidate.is_visible is None or candidate.is_visible)
        and (candidate.is_eligible is None or candidate.is_eligible)
        and (candidate.is_public is None or candidate.is_public)
    )


def _normalized_events(
    events: Iterable[EngagementEvent],
    candidate_ids: set[str],
    as_of: datetime,
    window: timedelta | None,
    max_per_actor_entity: int,
) -> list[tuple[EngagementEvent, str, datetime]]:
    window_start = as_of - window if window is not None else None
    exact_ids: set[str] = set()
    actor_counts: dict[tuple[str, str, str], int] = defaultdict(int)
    normalized: list[tuple[EngagementEvent, str, datetime]] = []

    for event in events:
        action = _normal_action(event)
        if action is None or event.artwork_id not in candidate_ids:
            continue

        timestamp = _utc(
            event.occurred_at or event.timestamp or event.created_at or as_of
        )
        if (
            timestamp is None
            or (window_start is not None and timestamp < window_start)
            or timestamp > as_of
        ):
            continue

        if event.event_id:
            event_key = event.event_id.strip()
            if event_key in exact_ids:
                continue
            exact_ids.add(event_key)

        actor = (event.user_id or "").strip()
        if actor:
            key = (event.artwork_id, actor, action)
            if actor_counts[key] >= max_per_actor_entity:
                continue
            actor_counts[key] += 1
        else:
            key = (event.artwork_id, "__unknown__", action)
            if actor_counts[key] >= max_per_actor_entity:
                continue
            actor_counts[key] += 1

        normalized.append((event, action, timestamp))
    return normalized


def rank_trending(request: EngagementScoringRequest) -> list[ScoredArtwork]:
    return _rank(request, mode="trending")


def rank_popular(request: EngagementScoringRequest) -> list[ScoredArtwork]:
    return _rank(request, mode="popularity")


def _rank(
    request: EngagementScoringRequest,
    mode: str,
) -> list[ScoredArtwork]:
    settings = get_settings()
    candidates = _eligible_candidates(request.candidates)
    if not candidates:
        return []

    as_of = _utc(request.as_of) or datetime.now(timezone.utc)
    overrides = request.config
    max_per_actor_entity = (
        overrides.max_events_per_actor_entity
        if overrides and overrides.max_events_per_actor_entity is not None
        else settings.max_events_per_actor_entity
    )

    if mode == "trending":
        window_hours = (
            overrides.trending_window_hours
            if overrides and overrides.trending_window_hours is not None
            else settings.trending_window_hours
        )
        half_life = (
            overrides.trending_half_life_hours
            if overrides and overrides.trending_half_life_hours is not None
            else settings.trending_half_life_hours
        )
        window = timedelta(hours=window_hours)
    else:
        window_days = (
            overrides.popularity_window_days
            if overrides and overrides.popularity_window_days is not None
            else settings.popularity_window_days
        )
        window = None if window_days <= 0 else timedelta(days=window_days)
        half_life = None

    candidate_ids = {candidate.artwork_id for candidate in candidates}
    all_events = [*request.events, *request.signals]
    normalized = _normalized_events(
        all_events,
        candidate_ids,
        as_of,
        window,
        max_per_actor_entity,
    )

    per_artwork: dict[str, list[tuple[EngagementEvent, str, datetime]]] = defaultdict(list)
    for item in normalized:
        per_artwork[item[0].artwork_id].append(item)

    scored: list[tuple[int, ScoredArtwork]] = []
    for index, candidate in enumerate(candidates):
        score = 0.0
        unique_actors: set[tuple[str, str]] = set()
        for event, action, timestamp in per_artwork.get(candidate.artwork_id, []):
            actor = (event.user_id or "").strip()
            if actor:
                unique_actors.add((action, actor))

            bot_factor = BOT_WEIGHT if event.is_bot else 1.0
            weight = SIGNAL_WEIGHTS[action] * bot_factor

            if mode == "trending" and half_life:
                age_hours = max(0.0, (as_of - timestamp).total_seconds() / 3600.0)
                weight *= math.pow(0.5, age_hours / half_life)

            score += weight

        if unique_actors:
            score *= 1.0 + (0.1 * math.log1p(len(unique_actors)))

        scored.append(
            (
                index,
                ScoredArtwork(
                    artwork_id=candidate.artwork_id,
                    score=round(score, 4),
                ),
            )
        )

    scored.sort(key=lambda item: (-item[1].score, item[0]))
    return [item for _, item in scored[: request.limit]]


def _eligible_candidates(
    candidates: Iterable[EngagementCandidate],
) -> list[EngagementCandidate]:
    eligible: list[EngagementCandidate] = []
    seen: set[str] = set()
    for candidate in candidates:
        if candidate.artwork_id not in seen and _discoverable(candidate):
            seen.add(candidate.artwork_id)
            eligible.append(candidate)
    return eligible
