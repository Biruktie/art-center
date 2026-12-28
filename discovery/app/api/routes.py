import logging

from fastapi import APIRouter, Depends, File, Form, HTTPException, Query, UploadFile, status
from pydantic import TypeAdapter, ValidationError

from app.core.config import get_settings
from app.core.security import verify_internal_token
from app.schemas.models import (
    EngagementScoringRequest,
    PersonalizedRecommendationRequest,
    RecommendationRequest,
    RecommendationResponse,
    SimilarArtworkCandidate,
    SimilarByImageResponse,
    SimilaritySearchResponse,
    TrendingResponse,
)
from app.services.image_recommender import rank_similar_candidates, validate_reference_image
from app.services.personalized_recommender import rank_personalized_recommendations
from app.services.popularity import rank_popular, rank_trending
from app.services.recommender import rank_recommendations
from app.services.similarity import search_similar_artworks

router = APIRouter()
logger = logging.getLogger(__name__)


@router.get("/health", tags=["Operations"])
def health() -> dict[str, str]:
    return {"status": "UP", "service": "artcenter-discovery"}


@router.post(
    "/v1/discovery/trending",
    response_model=TrendingResponse,
    dependencies=[Depends(verify_internal_token)],
    tags=["Discovery"],
)
def trending(payload: EngagementScoringRequest) -> TrendingResponse:
    try:
        results = rank_trending(payload)
        status_value = "partial" if not payload.events and not payload.signals else "ok"
        if not payload.candidates:
            status_value = "ok"
        return TrendingResponse(status=status_value, results=results)
    except Exception as exc:
        logger.error(
            "Trending scoring failed; returning an empty fallback: exceptionType=%s",
            type(exc).__name__,
        )
        return TrendingResponse(status="unavailable", results=[])


@router.post(
    "/v1/discovery/popular",
    response_model=TrendingResponse,
    dependencies=[Depends(verify_internal_token)],
    tags=["Discovery"],
)
def popular(payload: EngagementScoringRequest) -> TrendingResponse:
    try:
        results = rank_popular(payload)
        status_value = "partial" if not payload.events and not payload.signals else "ok"
        if not payload.candidates:
            status_value = "ok"
        return TrendingResponse(status=status_value, results=results)
    except Exception as exc:
        logger.error(
            "Popularity scoring failed; returning an empty fallback: exceptionType=%s",
            type(exc).__name__,
        )
        return TrendingResponse(status="unavailable", results=[])


@router.post(
    "/v1/recommendations",
    response_model=RecommendationResponse,
    dependencies=[Depends(verify_internal_token)],
    tags=["Discovery"],
)
def recommendations(payload: RecommendationRequest) -> RecommendationResponse:
    return RecommendationResponse(results=rank_recommendations(payload))


@router.post(
    "/v1/recommendations/personalized",
    response_model=RecommendationResponse,
    dependencies=[Depends(verify_internal_token)],
    tags=["Discovery"],
)
def personalized_recommendations(
    payload: PersonalizedRecommendationRequest,
) -> RecommendationResponse:
    return RecommendationResponse(results=rank_personalized_recommendations(payload))


@router.post(
    "/v1/similarity/search",
    response_model=SimilaritySearchResponse,
    dependencies=[Depends(verify_internal_token)],
    tags=["Discovery"],
)
async def similarity_search(
    file: UploadFile = File(...),
    limit: int = Query(default=8, ge=1, le=50),
) -> SimilaritySearchResponse:
    settings = get_settings()
    if file.content_type and not file.content_type.lower().startswith("image/"):
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="Reference file must be an image.",
        )

    raw = await file.read()
    if not raw:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="Uploaded image file must not be empty.",
        )
    if len(raw) > settings.max_image_bytes:
        raise HTTPException(
            status_code=status.HTTP_413_CONTENT_TOO_LARGE,
            detail="Uploaded image exceeds maximum allowed discovery payload size.",
        )

    try:
        results = search_similar_artworks(raw, limit=limit)
    except ValueError as exc:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail=str(exc),
        ) from exc
    return SimilaritySearchResponse(results=results)


@router.post(
    "/v1/recommendations/similar-by-image",
    response_model=SimilarByImageResponse,
    dependencies=[Depends(verify_internal_token)],
    tags=["Discovery"],
)
async def similar_by_image(
    file: UploadFile = File(...),
    candidates: str = Form(
        ...,
        description="JSON array of candidate visibility and visual features.",
    ),
    limit: int = Query(default=8, ge=1, le=50),
) -> SimilarByImageResponse:
    settings = get_settings()
    raw = await file.read(settings.max_image_bytes + 1)
    try:
        validate_reference_image(
            raw,
            file.filename,
            file.content_type,
            settings.max_image_bytes,
        )
    except OverflowError as exc:
        raise HTTPException(
            status_code=status.HTTP_413_CONTENT_TOO_LARGE,
            detail={"code": "REFERENCE_IMAGE_TOO_LARGE", "message": str(exc)},
        ) from exc
    except ValueError as exc:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail={"code": "INVALID_REFERENCE_IMAGE", "message": str(exc)},
        ) from exc

    try:
        parsed_candidates = TypeAdapter(list[SimilarArtworkCandidate]).validate_json(candidates)
    except ValidationError as exc:
        raise HTTPException(
            status_code=status.HTTP_422_UNPROCESSABLE_ENTITY,
            detail="Candidate metadata or visual features are invalid.",
        ) from exc
    if len(parsed_candidates) > settings.max_candidates:
        raise HTTPException(
            status_code=status.HTTP_422_UNPROCESSABLE_ENTITY,
            detail=f"No more than {settings.max_candidates} candidates may be submitted.",
        )

    try:
        results = rank_similar_candidates(raw, parsed_candidates, limit)
    except Exception as exc:
        logger.error(
            "Image similarity recommendation failed; returning no results: exceptionType=%s",
            type(exc).__name__,
        )
        return SimilarByImageResponse(
            status="unavailable",
            error="SIMILARITY_UNAVAILABLE",
            message="Visual similarity is temporarily unavailable; no results were returned.",
            results=[],
        )
    return SimilarByImageResponse(results=results)
