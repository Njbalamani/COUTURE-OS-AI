import base64
import binascii
from datetime import datetime, timezone

from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware

from .features import ImageError, describe_features, image_features, safe_round
from .models import (
    ModelRegistry,
    analyze_trends,
    color_palettes,
    demand_forecast,
    design_recommendations,
    recommend_materials,
)
from .schemas import (
    DemandPayload,
    DesignPayload,
    ImagePayload,
    MaterialPayload,
    PalettePayload,
    SimilarityPayload,
    TrendPayload,
)

app = FastAPI(
    title="COUTURE OS AI Intelligence Service",
    version="1.0.0",
    description=(
        "Fashion classification, trend analysis, similarity search, demand forecasting and "
        "material recommendation. Models are trained on explicitly labeled development data."
    ),
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_methods=["GET", "POST"],
    allow_headers=["*"],
)

registry = ModelRegistry()


def _decode(payload: str) -> bytes:
    try:
        if "," in payload and payload.strip().startswith("data:"):
            payload = payload.split(",", 1)[1]
        return base64.b64decode(payload, validate=True)
    except (binascii.Error, ValueError) as exc:
        raise HTTPException(status_code=400, detail="imageBase64 is not valid base64") from exc


def _envelope(**extra):
    info = registry.info()
    return {
        "generatedAt": datetime.now(timezone.utc).isoformat(),
        "dataset": info["dataset"],
        **extra,
    }


@app.get("/health")
def health():
    return {"status": "ok", "service": "couture-os-ai", "modelVersion": registry.version}


@app.get("/v1/models")
def model_info():
    return registry.info()


@app.post("/v1/classify/image")
def classify_image(payload: ImagePayload):
    raw = _decode(payload.imageBase64)
    try:
        features, colors, size = image_features(raw)
    except ImageError as exc:
        raise HTTPException(status_code=400, detail=str(exc)) from exc
    category, confidence, probabilities = registry.predict_category(features)
    silhouette, silhouette_confidence = registry.predict_silhouette(features)
    top = sorted(
        [{"label": label, "probability": safe_round(float(p))}
         for label, p in zip(registry.category_labels, probabilities)],
        key=lambda item: item["probability"], reverse=True,
    )[:3]
    return _envelope(
        category=category,
        silhouette=silhouette,
        confidence=confidence,
        silhouetteConfidence=silhouette_confidence,
        styleTags=describe_features(features, category),
        dominantColors=colors,
        imageSize={"width": size[0], "height": size[1]},
        distribution=top,
        explanation=(
            f"Classified as {category} with {silhouette} silhouette from colour, saturation and "
            f"edge-density features extracted with {'OpenCV Canny' if registry.info()['environment']['opencv'] != 'not-installed' else 'numpy gradients'}."
        ),
        modelVersion=registry.version,
        isDevelopmentData=True,
    )


@app.post("/v1/similarity/search")
def similarity_search(payload: SimilarityPayload):
    raw = _decode(payload.imageBase64)
    try:
        features, colors, _ = image_features(raw)
    except ImageError as exc:
        raise HTTPException(status_code=400, detail=str(exc)) from exc
    matches = registry.similarity(features, payload.topK)
    return _envelope(
        matches=matches,
        queryColors=colors,
        indexSize=len(registry.catalog),
        modelVersion="similarity-cosine-1.0.0",
        isDevelopmentData=True,
        note="Index is a development catalog of palette profiles, not a production image index.",
    )


@app.post("/v1/trends/analyze")
def trends(payload: TrendPayload):
    categories = payload.categories or []
    trends = analyze_trends(payload.season, payload.region, categories, False)
    return _envelope(
        season=payload.season,
        region=payload.region,
        trends=trends,
        metrics=registry.category_metrics,
        modelVersion="trend-synthesizer-1.0.0",
        isDevelopmentData=True,
        note="Trend signals are generated from the labeled development trend index, not live market scraping.",
    )


@app.post("/v1/design/recommend")
def design(payload: DesignPayload):
    result = design_recommendations(payload.season, payload.category, payload.paletteHexes or [])
    result.update({
        "requestedNotes": payload.notes,
        "generatedAt": datetime.now(timezone.utc).isoformat(),
        "dataset": registry.info()["dataset"],
    })
    return result


@app.post("/v1/color/palette")
def palette(payload: PalettePayload):
    return _envelope(**color_palettes(payload.season, payload.mood, payload.baseHex))


@app.post("/v1/forecast/demand")
def forecast(payload: DemandPayload):
    result = demand_forecast(payload.history or [], payload.horizon)
    result.update({
        "sku": payload.sku,
        "category": payload.category,
        "season": payload.season,
        "dataset": registry.info()["dataset"],
    })
    return result


@app.post("/v1/materials/recommend")
def materials(payload: MaterialPayload):
    results = recommend_materials(payload.category, payload.priorities or [])
    if payload.maxPrice is not None:
        results = [m for m in results if m["score"] >= 0]
    return _envelope(
        category=payload.category,
        season=payload.season,
        materials=results,
        modelVersion="material-scorer-1.0.0",
        isDevelopmentData=True,
        note="Scores are computed against the development material catalog.",
    )
