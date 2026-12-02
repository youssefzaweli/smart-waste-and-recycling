from unittest.mock import patch

from app.classifier.prompts import CATEGORY_PROMPTS
from tests.conftest import make_image


def test_health_is_up(client):
    response = client.get("/health")
    assert response.status_code == 200
    assert response.json()["status"] == "UP"


def test_analyze_returns_a_known_category_and_is_stored(client):
    with patch("app.services.analysis_service.fetch_guidance", return_value=None):
        response = client.post("/api/ai/analyze",
                               files={"file": ("bottle.png", make_image((30, 120, 200)), "image/png")},
                               data={"requestId": "42", "requestType": "COLLECTION_REQUEST"})
    assert response.status_code == 200
    body = response.json()
    analysis = body["analysis"]
    assert analysis["suggestedCategoryCode"] in CATEGORY_PROMPTS
    assert analysis["situation"] in {"OVERFLOWING_BIN", "ILLEGAL_DUMP", "NONE"}
    assert 0 < analysis["confidenceScore"] <= 1
    assert len(analysis["topK"]) == 3
    assert analysis["requestId"] == 42
    assert body["sortingGuidance"] is None          # MS4 indisponible : l'analyse reste valable

    stored = client.get(f"/api/ai/analyses/{analysis['id']}")
    assert stored.status_code == 200
    assert client.get("/api/ai/analyses", params={"requestId": 42}).json()[0]["id"] == analysis["id"]


def test_guidance_from_ms4_is_relayed_and_ms4_decides_recyclable(client):
    fake_guidance = {"category": {"code": "X", "recyclable": False}, "guidelines": []}
    with patch("app.services.analysis_service.fetch_guidance", return_value=fake_guidance):
        response = client.post("/api/ai/analyze",
                               files={"file": ("x.jpg", make_image((200, 10, 10), "JPEG"), "image/jpeg")})
    body = response.json()
    assert body["sortingGuidance"] == fake_guidance
    assert body["analysis"]["recyclable"] is False


def test_low_score_requires_human_review(client):
    with patch("app.services.analysis_service.get_settings") as settings, \
         patch("app.services.analysis_service.fetch_guidance", return_value=None):
        settings.return_value.review_threshold = 0.99
        settings.return_value.top_k = 3
        response = client.post("/api/ai/analyze",
                               files={"file": ("a.png", make_image((1, 2, 3)), "image/png")})
    assert response.json()["analysis"]["needsHumanReview"] is True


def test_rejects_non_image_files(client):
    response = client.post("/api/ai/analyze", files={"file": ("doc.txt", b"hello", "text/plain")})
    assert response.status_code == 415
    response = client.post("/api/ai/analyze", files={"file": ("fake.png", b"not an image", "image/png")})
    assert response.status_code == 400


def test_compare_detects_a_cleaned_place(client):
    dirty = make_image((20, 20, 20))     # simulé : image sombre = beaucoup de déchets
    clean = make_image((240, 240, 240))  # simulé : image claire = lieu propre
    response = client.post("/api/ai/compare",
                           files={"before": ("before.png", dirty, "image/png"),
                                  "after": ("after.png", clean, "image/png")},
                           data={"volunteerCollectionId": "7"})
    assert response.status_code == 200
    body = response.json()
    assert body["indicator"] == "IMPROVED"
    assert body["wasteScoreBefore"] > body["wasteScoreAfter"]
    assert client.get(f"/api/ai/comparisons/{body['id']}").json()["indicator"] == "IMPROVED"


def test_unknown_analysis_returns_404(client):
    assert client.get("/api/ai/analyses/999999").status_code == 404


def test_model_info_lists_ms4_category_codes(client):
    body = client.get("/api/ai/model").json()
    assert body["backend"] == "mock"
    assert "PAPER_CARDBOARD" in body["categories"]
