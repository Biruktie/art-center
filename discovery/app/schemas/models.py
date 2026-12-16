from pydantic import BaseModel, Field


class RecommendationRequest(BaseModel):
    user_id: str = Field(..., alias="userId")
    preferred_categories: list[str] = Field(default_factory=list, alias="preferredCategories")
    candidate_artwork_ids: list[str] = Field(default_factory=list, alias="candidateArtworkIds")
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
