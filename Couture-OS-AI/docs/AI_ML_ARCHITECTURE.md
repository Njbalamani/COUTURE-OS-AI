# AI / ML Architecture

## What is real

The AI engine is a FastAPI service in `ai-engine/`. It trains small development models at startup and exposes deterministic inference endpoints. It is intentionally honest: every response includes dataset provenance, model version and `isDevelopmentData: true` where applicable.

| Model | Implementation | Version |
|---|---|---|
| Garment category | scikit-learn logistic/linear pipeline; PyTorch MLP when Torch training succeeds | `style-classifier-{framework}-1.0.0` |
| Garment silhouette | scikit-learn classifier | `silhouette-classifier-sklearn-1.0.0` |
| Similarity | cosine similarity over palette vectors | `similarity-cosine-1.0.0` |
| Trend synthesis | deterministic development trend index | `trend-synthesizer-1.0.0` |
| Palette | HSL harmony rules | `palette-intelligence-1.0.0` |
| Demand | OLS on supplied history; baseline fallback | `demand-forecast-ols-1.0.0` |
| Material ranking | weighted transparent scoring | `material-scorer-1.0.0` |
| Design concept | rule-based concept synthesis | `design-conceptor-1.0.0` |

## Dataset

`ai-engine/app/development_data.py` defines the **Couture OS Development Style Set**, version `2026.1-dev`.

- Six categories: Eveningwear, Tailoring, Outerwear, Knitwear, Casual, Activewear.
- Four silhouettes per category.
- Default training set: 70 synthetic samples per category.
- Twelve palette profiles in the similarity catalogue.
- Eight materials in the development material catalogue.
- Trend library is synthetic; no live scraping.

## Feature extraction

```mermaid
flowchart LR
  A[Base64 image] --> B{Data URI?}
  B -->|yes| C[Strip prefix]
  B -->|no| D[Use payload]
  C --> E[Base64 decode]
  D --> E
  E --> F[Pillow open + RGB]
  F --> G{At least 16x16 and at most 12MB?}
  G -->|no| H[400 validation error]
  G -->|yes| I[Resize to 128x128]
  I --> J[Mean RGB x3 + RGB std x3]
  I --> K[Brightness + saturation]
  I --> L[Edge density via OpenCV Canny or NumPy gradient fallback]
  J --> M[9-dimensional feature vector]
  K --> M
  L --> M
  I --> N[96x96 median-cut dominant colours]
```

The vector is nine-dimensional: mean R/G/B, standard deviation R/G/B, brightness, saturation and edge density. The earlier phrase “16 features” was inaccurate; this document reflects the source.

## Training workflow

```mermaid
sequenceDiagram
  participant App as FastAPI startup
  participant Data as development_data.py
  participant SK as scikit-learn
  participant Torch as PyTorch
  participant Reg as ModelRegistry
  App->>Data: build_dataset(samples_per_category=70)
  Data-->>App: features, category labels, silhouette labels
  App->>SK: train/test split + classifier fit
  SK-->>App: accuracy and macro F1
  App->>Torch: optional MLP training
  Torch-->>App: metrics or fallback
  App->>Reg: store models, labels, catalogue vectors, metadata
  Reg-->>App: version + model info
```

Training happens in-process at startup for a zero-setup demo. Production should move training offline, version artefacts, validate on licensed data, monitor drift and require human approval.

## Inference workflow

```mermaid
sequenceDiagram
  actor User
  participant UI as Frontend
  participant API as Spring Boot
  participant AI as FastAPI
  participant MR as ModelRegistry
  User->>UI: Upload garment image
  UI->>API: POST /api/intelligence/classify
  API->>AI: POST /v1/classify/image
  AI->>AI: Validate/decode/features
  AI->>MR: predict category + silhouette
  MR-->>AI: labels, confidence, probabilities
  AI-->>API: category, palette, tags, explanation, metadata
  API-->>UI: sanitised response
  UI-->>User: editorial result card
```

## Clothing classification pipeline

```mermaid
flowchart LR
  Image --> Features --> CategoryModel
  Features --> SilhouetteModel
  CategoryModel --> Top3[Top-3 distribution]
  SilhouetteModel --> Silhouette[Silhouette + confidence]
  Features --> Tags[Style tags]
  Image --> Colors[Dominant colours]
  Top3 --> Envelope[JSON envelope]
  Silhouette --> Envelope
  Tags --> Envelope
  Colors --> Envelope
  Envelope -->|isDevelopmentData| Client
```

## Style recommendation pipeline

```mermaid
flowchart TB
  Season[Season] --> Design
  Category[Category] --> Design
  PaletteHints[Palette hints] --> Design
  Notes[Designer notes] --> Design
  Design --> Concepts[3 concept-only recommendations]
  Category --> Materials
  Priorities[Priorities: drape, sustainability, cost] --> Materials
  Materials --> Ranked[Ranked material cards]
  Trends[Trend index] --> Palette
  BaseHex[Base colour] --> Palette
  Palette --> Palettes[Harmonic palette families]
  Concepts --> Review[Human design review]
  Ranked --> Review
  Palettes --> Review
```

## Visual search pipeline

```mermaid
flowchart LR
  Query[Query image] --> Vector[Palette/colour feature vector]
  Catalog[12 development palette profiles] --> Norm[Normalise vectors]
  Vector --> Cosine[Cosine similarity]
  Norm --> Cosine
  Cosine --> TopK[Top K ranked matches]
  TopK --> Note[Return index size + development-data note]
```

This is **not** a deep embedding image search. It compares simple colour/palette profiles and is documented as a development demonstration.

## Personalisation and feedback loop

```mermaid
flowchart LR
  Interaction[Designer accepts/rejects concept] --> Feedback[Future feedback store]
  Feedback --> Retrain[Future offline retraining]
  Retrain --> Ranker[Future personalised ranker]
  Ranker --> Recommendation[Next recommendation]
  Recommendation --> Interaction
  classDef planned fill:#1b1020,stroke:#9b6cff,color:#ede0ff,stroke-dasharray:5 5;
  class Feedback,Retrain,Ranker planned;
```

**Planned.** There is no user style-profile entity, no interaction logging for learning, no collaborative filtering and no recommendation feedback API in v1. The loop is shown only to define a safe future architecture.

## Output contract

```json
{
  "dataset": {"name": "...", "version": "2026.1-dev", "isDevelopmentData": true},
  "modelVersion": "style-classifier-sklearn-1.0.0",
  "isDevelopmentData": true,
  "generatedAt": "2026-..."
}
```

## Security and privacy

- AI images are decoded in memory; the service does not persist them.
- Payload size is capped at 12 MB by the AI service and 25 MB by Spring multipart.
- Invalid image payloads return `400`.
- The AI service has no user/tenant storage; the backend owns identity and access.
- CORS on the AI service is permissive for internal development and must be restricted before public exposure.
- Do not send private customer images to this development service without consent.

## Limitations

- Synthetic training data, small feature set and no production evaluation.
- Style categories are broad and not suitable for automated merchandising decisions.
- Trend and demand outputs are illustrative.
- No model registry, artefact signing, drift detection, bias testing or GPU serving.
- No guarantee of accuracy on real runway photography, flat-lay images or diverse skin tones and garment textures.
