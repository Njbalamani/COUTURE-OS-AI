# Style Recommendation Engine

## Algorithm inventory

| Engine | Method | Status |
|---|---|---|
| Design concept | Category/season templates + palette hints + deterministic variation | Implemented |
| Material ranking | Weighted attribute scoring | Implemented |
| Palette | HSL harmony transformations | Implemented |
| Trend | Development trend library with confidence adjustment | Implemented |
| Demand | OLS regression on supplied history; baseline fallback | Implemented |
| Similarity | Cosine similarity over palette vectors | Implemented |
| Collaborative filtering | Interaction matrix | Not implemented |
| Deep style embedding | Learned image embeddings | Not implemented |
| Outfit ranking | Occasion/fit scoring | Not implemented |

## Recommendation pipeline

```mermaid
flowchart LR
  Context[Season, category, notes, priorities] --> Normalise
  Normalise --> FeatureMap[Feature and rule selection]
  FeatureMap --> Candidate[Candidate generation]
  Candidate --> Score[Transparent scoring]
  Score --> Rank[Sort and top-K]
  Rank --> Explain[Rationale + confidence]
  Explain --> Contract[modelVersion + isDevelopmentData]
  Contract --> UI
```

## Inputs and outputs

### Design recommendation

Input:

```json
{"season": "SS26", "category": "Eveningwear", "paletteHexes": ["#C9A227"], "notes": "liquid drape"}
```

Output: three recommendations, each with concept name, silhouette, palette, fabric story, rationale and `conceptOnly: true`.

### Material recommendation

Input: category and priorities such as `sustainability`, `drape`, `durability`, `cost`.

Output: ranked material catalogue entries with score and attribute explanation. Scores are against the synthetic development catalogue.

### Palette

Input: season, mood, base hex. Output: two or more palette families with hex colours and rationale.

### Demand forecast

Input: historical `{period, units}` points and horizon. Output: forecast points with lower/upper bounds and confidence. With insufficient history, a baseline method is used and labelled as such.

## Ranking and confidence

- Material score is a weighted sum of transparent attributes; it is not a learned ranker.
- Similarity score is cosine similarity; higher is closer.
- Forecast confidence is derived from fit/history quality and is not a calibrated statistical guarantee.
- Classification confidence comes from model probabilities and is not a production accuracy claim.

## Feedback loop (planned)

```mermaid
flowchart LR
  Recommend[Recommendation] --> Accept{Accepted?}
  Accept -- yes --> Positive[Positive signal]
  Accept -- no --> Negative[Negative signal]
  Positive --> Store[Feedback store]
  Negative --> Store
  Store --> Evaluate[Offline evaluation]
  Evaluate --> Retrain[Candidate ranker]
  Retrain --> Guardrail[Human + fairness review]
  Guardrail --> Recommend
  classDef planned fill:#1b1020,stroke:#9b6cff,color:#ede0ff,stroke-dasharray:5 5;
  class Store,Evaluate,Retrain,Guardrail planned;
```

The feedback loop is not implemented. It is documented as future architecture because a production styling system needs consent, evaluation and governance before learning from designers.

## Limitations

- No personalisation or wardrobe awareness.
- No real trend data or market prices.
- No size/fit modelling.
- No outfit generation.
- No A/B testing or online evaluation.
- Models are retrained on every AI service start; there is no artefact registry.
