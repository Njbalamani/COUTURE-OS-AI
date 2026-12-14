# Recommendation Tests

Recommendation contracts are tested in `ai-engine/tests` because the ranking logic lives in the AI service.

```powershell
cd ai-engine
python -m pytest -q
```

The assertions check that design recommendations, palettes and material rankings return deterministic structures with development-data metadata. Personalisation and collaborative filtering are not implemented, so there are no invented tests for them.
