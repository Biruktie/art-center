from io import BytesIO

from fastapi.testclient import TestClient
from PIL import Image

from app.core.config import get_settings
from app.main import app

client = TestClient(app)


def test_health() -> None:
    response = client.get("/health")
    assert response.status_code == 200
    assert response.json()["status"] == "UP"


def test_recommendations_requires_internal_token() -> None:
    response = client.post(
        "/v1/recommendations",
        json={"userId": "u1", "candidateArtworkIds": ["aw01", "aw02"]},
    )
    assert response.status_code == 401


def test_recommendations_with_valid_token() -> None:
    token = get_settings().discovery_internal_token
    response = client.post(
        "/v1/recommendations",
        headers={"X-Internal-Token": token},
        json={"userId": "u1", "candidateArtworkIds": ["aw01", "aw02"], "limit": 2},
    )
    assert response.status_code == 200
    body = response.json()
    assert len(body["results"]) == 2
    assert body["results"][0]["artworkId"] == "aw01"


def test_similarity_search_validates_image_and_returns_advisory_notice() -> None:
    token = get_settings().discovery_internal_token
    buf = BytesIO()
    Image.new("RGB", (32, 32), color=(212, 175, 55)).save(buf, format="PNG")
    buf.seek(0)

    response = client.post(
        "/v1/similarity/search",
        headers={"X-Internal-Token": token},
        files={"file": ("sample.png", buf, "image/png")},
    )
    assert response.status_code == 200
    body = response.json()
    assert "advisoryNotice" in body
    assert body["results"] == []
