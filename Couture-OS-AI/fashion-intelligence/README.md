# Fashion Intelligence

The fashion-intelligence domain is the editorial brain of COUTURE OS AI. In the current implementation it is delivered by the `ai-engine/` FastAPI service and orchestrated by `backend/.../IntelligenceController.java`; this folder is the architecture and capability index for that domain.

## Implemented capabilities

| Capability | Status | Implementation |
|---|---|---|
| Clothing image classification | Implemented | `POST /v1/classify/image`; 9 engineered colour, brightness, saturation and edge features |
| Silhouette prediction | Implemented | `ModelRegistry.predict_silhouette` with scikit-learn classifier |
| Dominant colour extraction | Implemented | `ai-engine/app/features.py` |
| Similarity search | Implemented | `POST /v1/similarity/search`; cosine similarity over a development palette catalogue |
| Trend analysis | Implemented | `POST /v1/trends/analyze`; synthetic development trend index |
| Palette intelligence | Implemented | `POST /v1/color/palette` |
| Demand forecasting | Implemented | `POST /v1/forecast/demand`; OLS or baseline fallback |
| Material recommendation | Implemented | `POST /v1/materials/recommend` |
| Live market scraping | Not implemented | Trend source is explicitly development data |
| Production image index | Not implemented | Similarity index contains palette profiles, not copyrighted images |

## Data contract

Every intelligence response exposes `dataset`, `modelVersion` and usually `isDevelopmentData`. The backend forwards a safe subset to the UI and records AI assets as `AI_CONCEPT` where relevant.

## Source map

- `ai-engine/app/features.py` — image decoding and feature extraction.
- `ai-engine/app/models.py` — model registry and domain algorithms.
- `ai-engine/app/development_data.py` — synthetic labels, trend index, material catalogue and similarity catalogue.
- `backend/src/main/java/com/coutureos/web/IntelligenceController.java` — authenticated API facade.
- `frontend/src/pages/Intelligence.tsx` — editorial intelligence workspace.

## Guardrail

The classifiers are trained on synthetic development data. They demonstrate an architecture and explainability path; they are not a substitute for a licensed production fashion dataset, human merchandising review or model validation.
