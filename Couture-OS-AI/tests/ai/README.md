# AI Engine Tests

FastAPI tests live in `ai-engine/tests/test_api.py` and run against the real application with synthetic data.

```powershell
cd ai-engine
python -m pytest -q
```

Coverage includes health/models, image validation, classification, similarity search, trends, palettes, design recommendations, demand forecasting and material recommendations. The suite does not claim production model accuracy; it validates contracts, determinism and failure handling.
