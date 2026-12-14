# COUTURE OS AI — Documentation

Welcome to the technical library for **COUTURE OS AI**, a premium fashion operating system for couture studios, material teams, ateliers and digital showrooms.

> **Implementation honesty:** This documentation describes the code in `Couture-OS-AI/`. Features that do not exist are labelled **planned** or **conceptual**. The AI models are trained on synthetic development data.

## Start here

| Document | What it answers |
|---|---|
| [PROJECT_OVERVIEW.md](PROJECT_OVERVIEW.md) | Vision, problem, scope and implemented capabilities |
| [SYSTEM_ARCHITECTURE.md](SYSTEM_ARCHITECTURE.md) | Services, boundaries, data flow, deployment and API workflow |
| [TECHNICAL_ARCHITECTURE.md](TECHNICAL_ARCHITECTURE.md) | Frontend, backend, AI, database and integration internals |
| [DATABASE_DESIGN.md](DATABASE_DESIGN.md) | Tables, relationships, constraints and migrations |
| [API_DOCUMENTATION.md](API_DOCUMENTATION.md) | Endpoint reference, auth, payloads and errors |
| [AI_ML_ARCHITECTURE.md](AI_ML_ARCHITECTURE.md) | Models, preprocessing, inference, limitations |
| [FASHION_INTELLIGENCE.md](FASHION_INTELLIGENCE.md) | Catalogue intelligence, trends, search and classification |
| [DIGITAL_STYLING.md](DIGITAL_STYLING.md) | Styling support, preferences and personalisation status |
| [STYLE_RECOMMENDATION_ENGINE.md](STYLE_RECOMMENDATION_ENGINE.md) | Ranking inputs, outputs and feedback-loop design |
| [FASHION_CATALOGUE.md](FASHION_CATALOGUE.md) | Garment, fabric, supplier and collection schemas |
| [USER_EXPERIENCE.md](USER_EXPERIENCE.md) | Journeys, navigation, pages and interface components |
| [DIGITAL_FASHION.md](DIGITAL_FASHION.md) | 3D garment scene, showroom and public showcase |
| [PRODUCT_MANAGEMENT.md](PRODUCT_MANAGEMENT.md) | Product, inventory and production workflows |
| [SECURITY_AND_PRIVACY.md](SECURITY_AND_PRIVACY.md) | Authentication, authorisation, uploads and privacy |
| [DEPLOYMENT.md](DEPLOYMENT.md) | Local, Docker Compose and Kubernetes operation |
| [TESTING.md](TESTING.md) | Suites, commands, actual results and limitations |
| [TROUBLESHOOTING.md](TROUBLESHOOTING.md) | Common failures and fixes |

## Architectural snapshot

```mermaid
flowchart LR
  U[Fashion studio user] -->|HTTPS| W[React + Vite frontend]
  W -->|REST / JWT| B[Spring Boot API]
  B -->|JPA / Flyway| D[(PostgreSQL)]
  B -->|HTTP| A[FastAPI AI engine]
  B -->|multipart| F[(Upload storage)]
  A -->|development models| M[Feature + ranking models]
  P[Public showroom visitor] -->|read only| W
  classDef lux fill:#120d18,stroke:#c9a227,color:#f6e7bd;
  classDef ai fill:#1b1020,stroke:#9b6cff,color:#ede0ff;
  class W,B,D,A,F,M lux; class A,M ai;
```

## Conventions

- **Implemented** means source code and tests exist in this repository.
- **Configured** means dependencies and configuration exist but the feature is not a critical runtime path.
- **Planned** means designed but not implemented.
- **Conceptual** means an architectural illustration only.
- All shell examples assume PowerShell on Windows and the project root `Couture-OS-AI/`.
