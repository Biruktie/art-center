from app.schemas.models import RecommendationRequest, ScoredArtwork


def rank_recommendations(request: RecommendationRequest) -> list[ScoredArtwork]:
    """Deterministic baseline ranker; replaceable with behavioral/embedding ranker later."""
    total = max(len(request.candidate_artwork_ids), 1)
    ranked: list[ScoredArtwork] = []
    for idx, artwork_id in enumerate(request.candidate_artwork_ids[: request.limit]):
        score = round(1.0 - (idx / (total + 1)), 4)
        ranked.append(ScoredArtwork(artwork_id=artwork_id, score=score))
    return ranked
