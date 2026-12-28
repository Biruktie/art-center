import math
from datetime import datetime
from typing import Literal

from pydantic import BaseModel, Field, field_validator


class CandidateMetadata(BaseModel):
    artwork_id: str = Field(..., alias="artworkId", min_length=1, max_length=128)
    category: str | None = Field(default=None, max_length=80)

    model_config = {"populate_by_name": True}

    @field_validator("artwork_id")
    @classmethod
    def validate_artwork_id(cls, value: str) -> str:
        trimmed = value.strip()
        if not trimmed:
            raise ValueError("Candidate artworkId must not be blank.")
        return trimmed


class RecommendationRequest(BaseModel):
    user_id: str = Field(..., alias="userId", min_length=1, max_length=128)
    preferred_categories: list[str] = Field(default_factory=list, alias="preferredCategories")
    candidate_artwork_ids: list[str] = Field(
        default_factory=list,
        alias="candidateArtworkIds",
        max_length=500,
    )
    candidate_metadata: list[CandidateMetadata] = Field(
        default_factory=list,
        alias="candidateMetadata",
        max_length=500,
    )
    limit: int = Field(default=12, ge=1, le=100)

    model_config = {"populate_by_name": True}

    @field_validator("user_id")
    @classmethod
    def validate_user_id(cls, value: str) -> str:
        trimmed = value.strip()
        if not trimmed:
            raise ValueError("userId must not be blank.")
        return trimmed


class PersonalizedArtworkCandidate(BaseModel):
    artwork_id: str = Field(..., alias="artworkId", min_length=1, max_length=128)
    is_public: bool = Field(..., alias="isPublic")
    category: str | None = Field(default=None, max_length=80)
    medium: str | None = Field(default=None, max_length=80)
    tags: list[str] = Field(default_factory=list, max_length=50)
    editorial_rank: int | None = Field(default=None, alias="editorialRank", ge=1)

    model_config = {"populate_by_name": True}

    @field_validator("artwork_id")
    @classmethod
    def validate_artwork_id(cls, value: str) -> str:
        trimmed = value.strip()
        if not trimmed:
            raise ValueError("Candidate artworkId must not be blank.")
        return trimmed


class RecommendationPreferences(BaseModel):
    categories: list[str] = Field(default_factory=list, max_length=20)
    mediums: list[str] = Field(default_factory=list, max_length=20)
    tags: list[str] = Field(default_factory=list, max_length=50)


class RecommendationBehaviorSignal(BaseModel):
    artwork_id: str = Field(..., alias="artworkId", min_length=1, max_length=128)
    action: Literal["view", "like", "save", "dismiss"]
    category: str | None = Field(default=None, max_length=80)
    medium: str | None = Field(default=None, max_length=80)
    tags: list[str] = Field(default_factory=list, max_length=50)

    model_config = {"populate_by_name": True}

    @field_validator("artwork_id")
    @classmethod
    def validate_artwork_id(cls, value: str) -> str:
        trimmed = value.strip()
        if not trimmed:
            raise ValueError("Behavior artworkId must not be blank.")
        return trimmed


class PersonalizedRecommendationRequest(BaseModel):
    candidates: list[PersonalizedArtworkCandidate] = Field(default_factory=list, max_length=500)
    editorial_artwork_ids: list[str] = Field(
        default_factory=list,
        alias="editorialArtworkIds",
        max_length=500,
    )
    preferences: RecommendationPreferences | None = None
    behavior_signals: list[RecommendationBehaviorSignal] = Field(
        default_factory=list,
        alias="behaviorSignals",
        max_length=1000,
    )
    search_sort: str | None = Field(default=None, alias="searchSort", max_length=50)
    limit: int = Field(default=12, ge=1, le=100)

    model_config = {"populate_by_name": True}


class ScoredArtwork(BaseModel):
    artwork_id: str = Field(..., alias="artworkId")
    score: float

    model_config = {"populate_by_name": True}


class RecommendationResponse(BaseModel):
    results: list[ScoredArtwork]


class SimilaritySearchResponse(BaseModel):
    advisory_notice: str = Field(
        default=(
            "Visual similarity is provided for discovery only and is not proof of "
            "authenticity, ownership, copyright, or provenance."
        ),
        alias="advisoryNotice",
    )
    results: list[ScoredArtwork]

    model_config = {"populate_by_name": True}


class SimilarArtworkCandidate(BaseModel):
    artwork_id: str = Field(..., alias="artworkId", min_length=1, max_length=128)
    is_visible: bool = Field(..., alias="isVisible")
    is_eligible: bool = Field(..., alias="isEligible")
    visual_features: list[float] = Field(..., alias="visualFeatures", min_length=24, max_length=24)

    model_config = {"populate_by_name": True}

    @field_validator("artwork_id")
    @classmethod
    def validate_artwork_id(cls, value: str) -> str:
        trimmed = value.strip()
        if not trimmed:
            raise ValueError("Candidate artworkId must not be blank.")
        return trimmed

    @field_validator("visual_features")
    @classmethod
    def validate_visual_features(cls, value: list[float]) -> list[float]:
        if any(not math.isfinite(feature) or not 0.0 <= feature <= 1.0 for feature in value):
            raise ValueError(
                "Candidate visualFeatures must be finite normalized values from 0 to 1."
            )
        return value


class SimilarByImageResponse(BaseModel):
    advisory_notice: str = Field(
        default=(
            "Visual similarity is provided for discovery only and is not proof of "
            "authenticity, ownership, copyright, or provenance."
        ),
        alias="advisoryNotice",
    )
    status: Literal["ok", "unavailable"] = "ok"
    error: str | None = None
    message: str | None = None
    results: list[ScoredArtwork]

    model_config = {"populate_by_name": True}


class EngagementCandidate(BaseModel):
    artwork_id: str = Field(..., alias="artworkId", min_length=1, max_length=128)
    is_discoverable: bool = Field(default=True, alias="isDiscoverable")
    discoverable: bool | None = None
    is_visible: bool | None = Field(default=None, alias="isVisible")
    is_eligible: bool | None = Field(default=None, alias="isEligible")
    is_public: bool | None = Field(default=None, alias="isPublic")

    model_config = {"populate_by_name": True}

    @field_validator("artwork_id")
    @classmethod
    def validate_artwork_id(cls, value: str) -> str:
        trimmed = value.strip()
        if not trimmed:
            raise ValueError("Engagement candidate artworkId must not be blank.")
        return trimmed


class EngagementEvent(BaseModel):
    artwork_id: str = Field(..., alias="artworkId", min_length=1, max_length=128)
    action: Literal[
        "view",
        "favorite",
        "like",
        "favourite",
        "save",
        "bookmark",
        "follow",
        "followed",
        "inquiry",
        "inquire",
        "exhibition_interest",
        "exhibition-interest",
        "exhibitionInterest",
    ] | None = None
    event_type: str | None = Field(default=None, alias="eventType")
    type: str | None = None
    kind: str | None = None
    event_id: str | None = Field(default=None, alias="eventId", max_length=128)
    user_id: str | None = Field(default=None, alias="userId", max_length=128)
    occurred_at: datetime | None = Field(default=None, alias="occurredAt")
    timestamp: datetime | None = None
    created_at: datetime | None = Field(default=None, alias="createdAt")
    is_bot: bool = Field(default=False, alias="isBot")

    model_config = {"populate_by_name": True}

    @field_validator("artwork_id")
    @classmethod
    def validate_artwork_id(cls, value: str) -> str:
        trimmed = value.strip()
        if not trimmed:
            raise ValueError("Engagement event artworkId must not be blank.")
        return trimmed


class EngagementRequest(BaseModel):
    candidates: list[EngagementCandidate] = Field(default_factory=list, max_length=500)
    events: list[EngagementEvent] = Field(default_factory=list, max_length=10000)
    signals: list[EngagementEvent] = Field(default_factory=list, max_length=10000)
    as_of: datetime | None = Field(default=None, alias="asOf")
    limit: int = Field(default=20, ge=1, le=100)

    model_config = {"populate_by_name": True}


class DiscoveryConfigOverrides(BaseModel):
    trending_window_hours: float | None = Field(default=None, alias="trendingWindowHours", ge=1)
    popularity_window_days: float | None = Field(default=None, alias="popularityWindowDays", ge=0)
    trending_half_life_hours: float | None = Field(
        default=None,
        alias="trendingHalfLifeHours",
        ge=1,
    )
    max_events_per_actor_entity: int | None = Field(
        default=None,
        alias="maxEventsPerActorEntity",
        ge=1,
    )

    model_config = {"populate_by_name": True}


class EngagementScoringRequest(EngagementRequest):
    config: DiscoveryConfigOverrides | None = None


class TrendingResponse(BaseModel):
    status: Literal["ok", "partial", "unavailable"] = "ok"
    results: list[ScoredArtwork]
