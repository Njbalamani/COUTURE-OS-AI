import hashlib
import math
from datetime import datetime, timezone

import numpy as np
from sklearn.linear_model import LogisticRegression
from sklearn.metrics import accuracy_score, f1_score
from sklearn.model_selection import train_test_split
from sklearn.pipeline import Pipeline
from sklearn.preprocessing import StandardScaler

from .development_data import (
    CATEGORY_PROFILES,
    DATASET_NAME,
    DATASET_NOTES,
    DATASET_VERSION,
    MATERIAL_CATALOG,
    SEASON_PALETTES,
    SIMILARITY_CATALOG,
    TREND_LIBRARY,
)
from .features import harmonic_palette, palette_features, safe_round

SEED = 42
HORIZON_DEFAULT = 4


def _hex_to_rgb(value):
    value = value.lstrip("#")
    return np.array([int(value[i:i + 2], 16) / 255.0 for i in (0, 2, 4)], dtype=np.float32)


def build_dataset(samples_per_category=70):
    rng = np.random.default_rng(SEED)
    features, categories, silhouettes = [], [], []
    for category, profile in CATEGORY_PROFILES.items():
        palette = np.array([_hex_to_rgb(h) for h in profile["palettes"]], dtype=np.float32)
        for _ in range(samples_per_category):
            base = palette[rng.integers(0, len(palette))]
            rgb = np.clip(base + rng.normal(0, 0.07, 3), 0.02, 0.98)
            spread = np.clip(np.abs(rng.normal(0.05, 0.025, 3)), 0.005, 0.25)
            brightness = rng.uniform(*profile["brightness"])
            saturation = rng.uniform(*profile["saturation"])
            edge = rng.uniform(*profile["edge"])
            features.append(np.concatenate([rgb, spread, [brightness, saturation, edge]]).astype(np.float32))
            categories.append(category)
            silhouettes.append(profile["silhouettes"][rng.integers(0, len(profile["silhouettes"]))])
    return np.array(features), np.array(categories), np.array(silhouettes)


def _train_sklearn(x_train, y_train, x_test, y_test):
    model = Pipeline([
        ("scale", StandardScaler()),
        ("clf", LogisticRegression(max_iter=1500, C=1.2, multi_class="multinomial")),
    ])
    model.fit(x_train, y_train)
    predictions = model.predict(x_test)
    metrics = {
        "accuracy": safe_round(accuracy_score(y_test, predictions)),
        "macroF1": safe_round(f1_score(y_test, predictions, average="macro")),
        "testSamples": int(len(y_test)),
    }
    return model, metrics


def _train_torch(x_train, y_train, x_test, y_test, labels):
    import torch
    import torch.nn as nn

    torch.manual_seed(SEED)
    index = {label: i for i, label in enumerate(labels)}
    y_train_idx = torch.tensor([index[v] for v in y_train], dtype=torch.long)
    y_test_idx = torch.tensor([index[v] for v in y_test], dtype=torch.long)
    xb_train = torch.tensor(x_train, dtype=torch.float32)
    xb_test = torch.tensor(x_test, dtype=torch.float32)

    net = nn.Sequential(
        nn.Linear(x_train.shape[1], 32), nn.ReLU(),
        nn.Linear(32, 16), nn.ReLU(),
        nn.Linear(16, len(labels)),
    )
    optimizer = torch.optim.Adam(net.parameters(), lr=0.02)
    loss_fn = nn.CrossEntropyLoss()
    net.train()
    for _ in range(180):
        optimizer.zero_grad()
        loss = loss_fn(net(xb_train), y_train_idx)
        loss.backward()
        optimizer.step()
    net.eval()
    with torch.no_grad():
        predictions = net(xb_test).argmax(dim=1).numpy()
    predicted_labels = [labels[i] for i in predictions]
    metrics = {
        "accuracy": safe_round(accuracy_score(y_test, predicted_labels)),
        "macroF1": safe_round(f1_score(y_test, predicted_labels, average="macro")),
        "testSamples": int(len(y_test)),
    }
    return net, labels, metrics


class ModelRegistry:
    def __init__(self):
        x, categories, silhouettes = build_dataset()
        self.category_labels = sorted(set(categories.tolist()))
        x_train, x_test, y_train, y_test = train_test_split(
            x, categories, test_size=0.25, random_state=SEED, stratify=categories)
        self.category_model, sk_metrics = _train_sklearn(x_train, y_train, x_test, y_test)
        _, _, sil_train, sil_test = train_test_split(
            x, silhouettes, test_size=0.25, random_state=SEED, stratify=silhouettes)
        self.silhouette_model, self.silhouette_metrics = _train_sklearn(
            x_train, sil_train, x_test, sil_test)

        self.category_framework = "scikit-learn"
        self.category_metrics = sk_metrics
        self.torch_model = None
        self.torch_labels = None
        try:
            net, labels, torch_metrics = _train_torch(x_train, y_train, x_test, y_test, self.category_labels)
            self.category_framework = "pytorch"
            self.category_metrics = torch_metrics
            self.torch_model = net
            self.torch_labels = labels
        except Exception:
            self.torch_model = None

        self.version = f"style-classifier-{self.category_framework}-1.0.0"
        self.silhouette_version = "silhouette-classifier-sklearn-1.0.0"
        self.trained_at = datetime.now(timezone.utc).isoformat()
        self.sample_count = int(len(x))
        self.catalog = []
        for item in SIMILARITY_CATALOG:
            vector = palette_features(item["colors"])
            self.catalog.append({**item, "vector": vector})
        self.catalog_matrix = np.vstack([c["vector"] for c in self.catalog])
        self.catalog_matrix = self.catalog_matrix / np.linalg.norm(self.catalog_matrix, axis=1, keepdims=True)

    def predict_category(self, features):
        row = features.reshape(1, -1)
        if self.torch_model is not None:
            import torch
            with torch.no_grad():
                logits = self.torch_model(torch.tensor(row, dtype=torch.float32))
                probabilities = torch.softmax(logits, dim=1).numpy()[0]
            index = int(np.argmax(probabilities))
            return self.torch_labels[index], safe_round(probabilities[index]), probabilities
        probabilities = self.category_model.predict_proba(row)[0]
        index = int(np.argmax(probabilities))
        return self.category_model.classes_[index], safe_round(probabilities[index]), probabilities

    def predict_silhouette(self, features):
        row = features.reshape(1, -1)
        probabilities = self.silhouette_model.predict_proba(row)[0]
        index = int(np.argmax(probabilities))
        return self.silhouette_model.classes_[index], safe_round(probabilities[index])

    def similarity(self, features, top_k=5):
        vector = features / max(np.linalg.norm(features), 1e-6)
        scores = self.catalog_matrix @ vector
        ranked = sorted(zip(self.catalog, scores), key=lambda pair: pair[1], reverse=True)
        matches = []
        for item, score in ranked[:max(1, min(top_k, len(self.catalog)))]:
            matches.append({
                "assetLabel": item["label"],
                "category": item["category"],
                "palette": item["colors"],
                "score": safe_round(max(0.0, float(score))),
            })
        return matches

    def info(self):
        import platform
        environment = {"python": platform.python_version(), "numpy": np.__version__}
        try:
            import cv2
            environment["opencv"] = cv2.__version__
        except Exception:
            environment["opencv"] = "not-installed"
        try:
            import torch
            environment["torch"] = torch.__version__
        except Exception:
            environment["torch"] = "not-installed"
        return {
            "models": [
                {
                    "name": "Fashion style classifier",
                    "version": self.version,
                    "framework": self.category_framework,
                    "task": "category classification",
                    "classes": self.category_labels,
                    "metrics": self.category_metrics,
                },
                {
                    "name": "Silhouette classifier",
                    "version": self.silhouette_version,
                    "framework": "scikit-learn",
                    "task": "silhouette classification",
                    "classes": sorted({s for p in CATEGORY_PROFILES.values() for s in p["silhouettes"]}),
                    "metrics": self.silhouette_metrics,
                },
            ],
            "dataset": {
                "name": DATASET_NAME,
                "version": DATASET_VERSION,
                "samples": self.sample_count,
                "notes": DATASET_NOTES,
                "isDevelopmentData": True,
            },
            "environment": environment,
            "trainedAt": self.trained_at,
        }


def analyze_trends(season, region, categories, persist=False):
    rng_seed = int(hashlib.sha256(f"{season}|{region}|{','.join(sorted(categories))}".encode()).hexdigest()[:8], 16)
    rng = np.random.default_rng(rng_seed)
    trends = []
    for item in TREND_LIBRARY:
        if season in item["seasons"] or not season:
            if categories and item["category"] not in categories:
                continue
            confidence = item["baseConfidence"] + float(rng.normal(0, 0.02))
            confidence = safe_round(max(0.35, min(0.97, confidence)))
            trends.append({
                "category": item["category"],
                "title": item["title"],
                "direction": item["direction"],
                "confidence": confidence,
                "summary": item["summary"],
                "colorHexes": item["colorHexes"],
                "source": f"development trend index ({region or 'global'})",
            })
    if not trends:
        trends = [{
            "category": "Signal", "title": "Insufficient season coverage", "direction": "STABLE",
            "confidence": 0.4,
            "summary": "Development data does not cover this season; treat as low-confidence placeholder.",
            "colorHexes": [], "source": "development trend index",
        }]
    return trends


def demand_forecast(history, horizon=HORIZON_DEFAULT):
    horizon = max(1, min(int(horizon or HORIZON_DEFAULT), 12))
    points = []
    if history and len(history) >= 3:
        values = np.array([float(h.get("units", 0)) for h in history], dtype=float)
        index = np.arange(len(values), dtype=float)
        slope, intercept = np.polyfit(index, values, 1)
        residuals = values - (slope * index + intercept)
        sigma = float(np.std(residuals)) if np.std(residuals) > 0 else float(np.mean(values) * 0.08)
        base = max(1.0, float(np.mean(values[-3:])))
        last_period = history[-1].get("period", f"P{len(history)}")
        start = len(values)
        for step in range(horizon):
            predicted = max(0.0, slope * (start + step) + intercept)
            points.append({
                "period": f"{last_period}+{step + 1}",
                "forecast": int(round(predicted)),
                "lower": int(round(max(0, predicted - 1.96 * sigma))),
                "upper": int(round(predicted + 1.96 * sigma)),
            })
        confidence = safe_round(max(0.3, min(0.92, 1.0 - sigma / max(base, 1.0))), 2)
        if len(values) < 5:
            confidence = safe_round(confidence * 0.8, 2)
        return {
            "method": "ordinary-least-squares with residual interval",
            "points": points,
            "confidence": confidence,
            "observations": len(values),
            "modelVersion": "demand-forecast-ols-1.0.0",
            "isDevelopmentData": True,
        }
    baseline_by_category = {
        "Eveningwear": 120, "Tailoring": 210, "Outerwear": 260,
        "Knitwear": 180, "Casual": 340, "Activewear": 300,
    }
    base = baseline_by_category.get("Tailoring", 200)
    for step in range(horizon):
        points.append({
            "period": f"P{step + 1}",
            "forecast": base + step * 6,
            "lower": int(base * 0.75) + step * 6,
            "upper": int(base * 1.25) + step * 6,
        })
    return {
        "method": "development baseline (insufficient history)",
        "points": points,
        "confidence": 0.35,
        "observations": len(history or []),
        "modelVersion": "demand-forecast-baseline-1.0.0",
        "isDevelopmentData": True,
    }


def recommend_materials(category, priorities):
    priority_weights = {"sustainability": 0.45, "durability": 0.3, "drape": 0.25, "cost": 0.2}
    active = [p for p in (priorities or []) if p in priority_weights] or list(priority_weights)
    results = []
    for material in MATERIAL_CATALOG:
        category_match = 1.0 if category in material["categories"] else 0.45
        score = 0.5 * category_match
        weight_total = 0.5
        for priority in active:
            weight = priority_weights[priority]
            value = material.get(priority, 0.5)
            if priority == "cost":
                value = 1.0 - value
            score += weight * value
            weight_total += weight
        normalized = safe_round(score / weight_total)
        reasons = [f"category fit: {category or 'general'}"]
        for priority in active:
            reasons.append(f"{priority} {safe_round(material.get(priority, 0.5), 2)}")
        results.append({
            "name": material["name"],
            "composition": material["composition"],
            "palette": material["colors"],
            "score": normalized,
            "reasons": reasons,
        })
    results.sort(key=lambda item: item["score"], reverse=True)
    return results[:5]


def design_recommendations(season, category, palette_hints):
    season_info = SEASON_PALETTES.get(season, SEASON_PALETTES["SS26"])
    profiles = CATEGORY_PROFILES.get(category, CATEGORY_PROFILES["Eveningwear"])
    materials = recommend_materials(category, ["sustainability", "drape"])
    trends = analyze_trends(season, "global", [])
    recommendations = []
    for index, silhouette in enumerate(profiles["silhouettes"][:3]):
        trend = trends[index % len(trends)]
        colors = season_info["colors"][:2] + ([palette_hints[0]] if palette_hints else [season_info["colors"][2]])
        recommendations.append({
            "title": f"{season_info['name']} / {silhouette}",
            "silhouette": silhouette,
            "colors": colors,
            "materials": [materials[0]["name"], materials[1]["name"]] if len(materials) > 1 else [materials[0]["name"]],
            "trendAnchor": trend["title"],
            "rationale": (
                f"{silhouette} inherits the {season} {season_info['mood']} palette and anchors on the "
                f"{trend['title']} signal ({trend['direction'].lower()}, confidence {trend['confidence']})."
            ),
            "confidence": safe_round(0.55 + 0.35 * trend["confidence"], 2),
            "conceptOnly": True,
        })
    return {
        "season": season or "SS26",
        "category": category or "Eveningwear",
        "recommendations": recommendations,
        "modelVersion": "design-conceptor-1.0.0",
        "isDevelopmentData": True,
    }


def color_palettes(season, mood, base_hex):
    season_info = SEASON_PALETTES.get(season, SEASON_PALETTES["SS26"])
    palettes = [{
        "name": season_info["name"],
        "mood": season_info["mood"],
        "colors": season_info["colors"],
        "rationale": f"Curated {season or 'SS26'} seasonal palette from development trend index.",
    }]
    if base_hex:
        palettes.append({
            "name": "Harmonic expansion",
            "mood": mood or "custom",
            "colors": harmonic_palette(base_hex),
            "rationale": "HSL-harmonic expansion around the requested base colour.",
        })
    else:
        alt = SEASON_PALETTES["FW26"] if season != "FW26" else SEASON_PALETTES["SS26"]
        palettes.append({
            "name": alt["name"],
            "mood": alt["mood"],
            "colors": alt["colors"],
            "rationale": "Contrasting seasonal palette for capsule development.",
        })
    return {
        "season": season or "SS26",
        "mood": mood,
        "palettes": palettes,
        "modelVersion": "palette-intelligence-1.0.0",
        "isDevelopmentData": True,
    }
