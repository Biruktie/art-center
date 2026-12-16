from io import BytesIO

import numpy as np
from PIL import Image, UnidentifiedImageError

from app.schemas.models import ScoredArtwork


def extract_color_histogram(image_bytes: bytes, bins: int = 8) -> np.ndarray:
    """Extract a normalized RGB color histogram vector from uploaded reference image bytes."""
    try:
        with Image.open(BytesIO(image_bytes)) as img:
            rgb = img.convert("RGB").resize((128, 128))
            arr = np.asarray(rgb, dtype=np.float32)
    except UnidentifiedImageError as exc:
        raise ValueError("Unsupported or corrupted image file.") from exc

    hist_parts = [
        np.histogram(arr[:, :, ch], bins=bins, range=(0.0, 256.0))[0] for ch in range(3)
    ]
    vec = np.concatenate(hist_parts).astype(np.float32)
    norm = float(np.linalg.norm(vec))
    return vec / norm if norm > 0 else vec


def search_similar_artworks(
    image_bytes: bytes,
    index: dict[str, np.ndarray] | None = None,
    limit: int = 8,
) -> list[ScoredArtwork]:
    """Compare query histogram against indexed artwork vectors using cosine similarity."""
    query_vec = extract_color_histogram(image_bytes)
    if not index:
        return []

    scored: list[ScoredArtwork] = []
    for artwork_id, target_vec in index.items():
        similarity = float(np.dot(query_vec, target_vec))
        scored.append(ScoredArtwork(artwork_id=artwork_id, score=round(max(0.0, similarity), 4)))

    scored.sort(key=lambda item: item.score, reverse=True)
    return scored[:limit]
