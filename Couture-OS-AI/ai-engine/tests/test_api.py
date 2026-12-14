import base64
import io

import pytest
from fastapi.testclient import TestClient
from PIL import Image

from app.main import app

client = TestClient(app)


def _image(color=(201, 162, 39), size=(96, 96)):
    image = Image.new("RGB", size, color)
    buffer = io.BytesIO()
    image.save(buffer, format="PNG")
    return base64.b64encode(buffer.getvalue()).decode()


def test_health_and_models():
    health = client.get("/health")
    assert health.status_code == 200
    assert health.json()["status"] == "ok"
    info = client.get("/v1/models").json()
    assert info["dataset"]["isDevelopmentData"] is True
    assert len(info["models"]) == 2
    assert info["models"][0]["metrics"]["accuracy"] > 0.5


def test_classification_returns_labeled_concept():
    response = client.post("/v1/classify/image", json={"imageBase64": _image(), "filename": "look.png"})
    assert response.status_code == 200, response.text
    body = response.json()
    assert body["isDevelopmentData"] is True
    assert body["category"] in {"Eveningwear", "Tailoring", "Outerwear", "Knitwear", "Casual", "Activewear"}
    assert 0 <= body["confidence"] <= 1
    assert isinstance(body["dominantColors"], list) and body["dominantColors"]


def test_invalid_image_rejected():
    response = client.post("/v1/classify/image", json={"imageBase64": base64.b64encode(b"not-an-image").decode()})
    assert response.status_code == 400


def test_similarity_search():
    response = client.post("/v1/similarity/search", json={"imageBase64": _image(), "topK": 3})
    assert response.status_code == 200
    matches = response.json()["matches"]
    assert len(matches) == 3
    scores = [m["score"] for m in matches]
    assert scores == sorted(scores, reverse=True)


def test_trends_and_palette():
    trends = client.post("/v1/trends/analyze", json={"season": "SS26", "region": "EU"}).json()
    assert trends["trends"]
    palette = client.post("/v1/color/palette", json={"season": "SS26", "baseHex": "#C9A227"}).json()
    assert len(palette["palettes"]) >= 2
    assert all(color.startswith("#") for color in palette["palettes"][0]["colors"])


def test_forecast_with_history():
    history = [{"period": "W1", "units": 100}, {"period": "W2", "units": 112},
               {"period": "W3", "units": 118}, {"period": "W4", "units": 130},
               {"period": "W5", "units": 141}]
    body = client.post("/v1/forecast/demand", json={"history": history, "horizon": 3}).json()
    assert len(body["points"]) == 3
    assert body["confidence"] > 0.3
    assert all(point["lower"] <= point["forecast"] <= point["upper"] for point in body["points"])


def test_material_and_design():
    materials = client.post("/v1/materials/recommend",
                            json={"category": "Eveningwear", "priorities": ["sustainability", "drape"]}).json()
    assert materials["materials"]
    design = client.post("/v1/design/recommend", json={"season": "SS26", "category": "Eveningwear"}).json()
    assert len(design["recommendations"]) == 3
    assert all(item["conceptOnly"] for item in design["recommendations"])
