# Recommendation Engine

The current recommendation surface is a deterministic, explainable development engine inside `ai-engine/app/models.py`, exposed through authenticated backend routes. It is not a collaborative-filtering or deep-learning recommender.

## Implemented recommendation paths

| Path | Input | Output | Status |
|---|---|---|---|
| Design concepts | season, category, palette hints, notes | concept name, palette, silhouette, fabric story, rationale | Implemented |
| Material ranking | category and priorities | scored material catalogue entries | Implemented |
| Seasonal trends | season, region, categories | direction, confidence, summary, colours | Implemented |
| Colour palettes | season, mood, base colour | primary/secondary/accent palette with rationale | Implemented |
| Demand forecast | historical points and horizon | OLS forecast or baseline fallback | Implemented |
| Similarity retrieval | image and topK | cosine-ranked development palette profiles | Implemented |
| User-personalised ranking | style profile and behaviour | — | Planned |
| Collaborative filtering | interaction matrix | — | Planned |

## Ranking and safety

- Engineered image features are normalised; similarity uses cosine distance.
- Material scores are transparent weighted rules over catalogue attributes.
- Trend and forecast outputs are explicitly development data.
- AI-generated garments must be reviewed and annotated before approval.
- No recommendation claims to be trained on live customer behaviour.

## Source map

- `ai-engine/app/models.py`
- `ai-engine/app/development_data.py`
- `backend/src/main/java/com/coutureos/web/IntelligenceController.java`
- `frontend/src/pages/Intelligence.tsx`
- `docs/STYLE_RECOMMENDATION_ENGINE.md`
