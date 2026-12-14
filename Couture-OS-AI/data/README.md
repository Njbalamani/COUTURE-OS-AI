# Data

This folder contains sample and documentation data only. Runtime fashion records are seeded into the database by `DataSeeder.java`; AI model inputs are generated deterministically from `ai-engine/app/development_data.py`.

## Data policy

- No private customer images, personal style profiles or production credentials are stored here.
- The AI dataset is synthetic and explicitly labelled development data.
- Sample files are safe to share and are not used as production training data.
- Add real datasets only with documented licensing, consent and retention rules.

## Structure

```text
data/
├── datasets/
│   └── README.md
└── samples/
    └── trend-signals.sample.json
```
