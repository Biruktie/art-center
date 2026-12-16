from fastapi import APIRouter, Depends, File, HTTPException, Query, UploadFile, status

from app.core.security import verify_internal_token
from app.schemas.models import (
    RecommendationRequest,
    RecommendationResponse,
    SimilaritySearchResponse,
)
from app.services.recommender import rank_recommendations
from app.services.similarity import search_similar_artworks

router = APIRouter()


@router.get("/health", tags=["Operations"])
def health() -> dict[str, str]:
    return {"status": "UP", "service": "artcenter-discovery"}


@router.post(
    "/v1/recommendations",
    response_model=RecommendationResponse,
    dependencies=[Depends(verify_internal_token)],
    tags=["Discovery"],
)
def recommendations(payload: RecommendationRequest) -> RecommendationResponse:
    return RecommendationResponse(results=rank_recommendations(payload))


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
    raw = await file.read()
    try:
        results = search_similar_artworks(raw, limit=limit)
    except ValueError as exc:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail=str(exc),
        ) from exc
    return SimilaritySearchResponse(results=results)
