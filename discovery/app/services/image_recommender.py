import warnings
from collections.abc import Sequence
from io import BytesIO
from pathlib import PurePath

import numpy as np
from PIL import Image, UnidentifiedImageError

from app.schemas.models import ScoredArtwork, SimilarArtworkCandidate
from app.services.similarity import extract_color_histogram

_ALLOWED_IMAGE_TYPES = {
    "image/jpeg": {"jpg", "jpeg"},
    "image/png": {"png"},
    "image/webp": {"webp"},
}


def validate_reference_image(
    image_bytes: bytes,
    filename: str | None,
    content_type: str | None,
    max_bytes: int,
) -> None:
    if not image_bytes:
        raise ValueError("Reference image file must not be empty.")
    if len(image_bytes) > max_bytes:
        raise OverflowError("Reference image exceeds the maximum allowed size.")

    normalized_type = (content_type or "").lower()
    extension = PurePath(filename or "").suffix.removeprefix(".").lower()
    allowed_extensions = _ALLOWED_IMAGE_TYPES.get(normalized_type)
    if allowed_extensions is None or extension not in allowed_extensions:
        raise ValueError("Only matching JPEG, PNG, and WebP image files are supported.")

    try:
        with warnings.catch_warnings():
            warnings.simplefilter("error", Image.DecompressionBombWarning)
            with Image.open(BytesIO(image_bytes)) as image:
                image.verify()
            with Image.open(BytesIO(image_bytes)) as image:
                image.convert("RGB").load()
    except (
        Image.DecompressionBombError,
        Image.DecompressionBombWarning,
        OSError,
        ValueError,
        UnidentifiedImageError,
    ) as exc:
        raise ValueError("Reference image is corrupt or unsupported.") from exc


def rank_similar_candidates(
    image_bytes: bytes,
    candidates: Sequence[SimilarArtworkCandidate],
    limit: int,
) -> list[ScoredArtwork]:
    """Rank visible, eligible candidates by cosine similarity to the reference histogram."""
    query = extract_color_histogram(image_bytes)
    scored: list[ScoredArtwork] = []
    seen: set[str] = set()
    for candidate in candidates:
        if not candidate.is_visible or not candidate.is_eligible:
            continue
        if candidate.artwork_id in seen:
            continue
        seen.add(candidate.artwork_id)

        target = np.asarray(candidate.visual_features, dtype=np.float32)
        target_norm = float(np.linalg.norm(target))
        similarity = float(np.dot(query, target / target_norm)) if target_norm > 0 else 0.0
        scored.append(
            ScoredArtwork(
                artwork_id=candidate.artwork_id,
                score=round(min(1.0, max(0.0, similarity)), 4),
            )
        )

    scored.sort(key=lambda item: item.score, reverse=True)
    return scored[:limit]
