<div align="center">

<img src="./Couture-OS-AI/assets/branding/hero-banner.svg" alt="COUTURE OS AI premium fashion intelligence banner" width="100%" />

# COUTURE-OS-AI

**A couture operating system where haute couture, artificial intelligence and digital runway storytelling meet.**

[![Java 21](https://img.shields.io/badge/Java-21-007396?logo=openjdk&logoColor=white)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![React](https://img.shields.io/badge/React-19-61DAFB?logo=react&logoColor=white)](https://react.dev/)
[![FastAPI](https://img.shields.io/badge/FastAPI-0.115-009485?logo=fastapi&logoColor=white)](https://fastapi.tiangolo.com/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-336791?logo=postgresql&logoColor=white)](https://www.postgresql.org/)
[![License: MIT](https://img.shields.io/badge/License-MIT-C9A227?logo=opensourceinitiative&logoColor=white)](./Couture-OS-AI/LICENSE)

**[Open the complete technical handbook →](./Couture-OS-AI/README.md)**

</div>

---

## The atelier, reimagined

COUTURE-OS-AI is an AI-assisted fashion operating system for a modern couture house. It brings collection planning, garment construction, fabric intelligence, suppliers, production, sustainability, auditability and immersive digital showrooms into one premium workspace.

It is deliberately honest about intelligence: every AI concept is labelled as development data, every generated garment is flagged, and approval always requires a human reviewer note.

<img src="./Couture-OS-AI/assets/illustrations/ai-couture-studio.svg" alt="Original anime-inspired AI couture studio illustration" width="100%" />

## Problem statement

Creative teams still coordinate collections across spreadsheets, folders, chat threads and factory emails. The visual idea survives, but its context does not: which fabric was chosen, who revised it, how it is produced, whether it is traceable and how it should be presented publicly.

COUTURE-OS-AI solves that fragmentation with one tenant-scoped source of truth and a calm editorial interface that keeps the garment at the centre.

## Vision

To make a fashion house feel like a single intelligent atelier: expressive enough for designers, rigorous enough for manufacturers, transparent enough for auditors and beautiful enough for a runway audience.

## Objectives

| Objective | Outcome |
|---|---|
| Unify the studio | Collections, garments, materials, production and sustainability in one system |
| Keep tenants safe | All studio records scoped by authenticated tenant |
| Assist, do not replace | Explainable AI with development-data labels and human review |
| Make couture tangible | Stylised 3D garment lab and publishable digital showroom |
| Stay maintainable | Typed frontend, layered backend, versioned migrations and automated tests |
| Present beautifully | Luxury visual system with original anime-inspired artwork |

## Key features

| Feature | Status | Where |
|---|---|---|
| Tenant-aware JWT workspace | Implemented | Spring Security + React auth context |
| Collection and garment studio | Implemented | `/studio`, `/garment-studio` |
| Fabric, supplier and inventory library | Implemented | `/textiles` |
| Production orders and quality gates | Implemented | `/manufacturing` |
| Sustainability and circularity analytics | Implemented | `/sustainability` |
| AI classification and palettes | Implemented, development models | `/intelligence` |
| Trend and demand signals | Implemented, synthetic data | `/intelligence` |
| 3D garment lab and digital runway | Implemented, stylised | `/garment-studio`, `/showroom` |
| Public showroom | Implemented | `/showcase/aurora-runway` |
| Audit ledger | Implemented, role-restricted | `/audit` |
| Outfit generation / checkout / live trends | Planned | See roadmap |

## Fashion intelligence overview

<img src="./Couture-OS-AI/assets/illustrations/fashion-intelligence-network.svg" alt="Fashion intelligence network illustration" width="100%" />

The intelligence service extracts colour, brightness, saturation and edge features from an image, predicts category and silhouette using small development models, extracts dominant colours, and ranks materials or design concepts from transparent rule sets. It is designed to be understandable, replaceable and safe to demonstrate.

## AI-powered styling capabilities

| Capability | Status | Note |
|---|---|---|
| Design concept generation | Implemented | Three concept-only recommendations per request |
| Palette intelligence | Implemented | HSL harmony families |
| Material scoring | Implemented | Transparent weights over the development catalogue |
| Similarity search | Implemented | Cosine similarity over palette profiles |
| Personal styling profile | Planned | No user style data is stored |
| Outfit generation | Planned | No outfit entity or API exists |
| Virtual try-on | Planned | Not implemented |

## Technology stack

| Layer | Technology | Responsibility |
|---|---|---|
| Frontend | React 19, TypeScript, Vite | Editorial studio interface |
| Visual 3D | three.js, React Three Fiber, drei | Garment forms and digital runway |
| Backend | Java 21, Spring Boot 3.4 | REST APIs, security, business rules |
| Persistence | PostgreSQL 16, Flyway, JPA | Durable tenant-scoped records |
| Development DB | H2 | Zero-install local demo |
| AI | Python 3.12, FastAPI, NumPy, scikit-learn, PyTorch, Pillow, OpenCV | Fashion intelligence |
| Tests | Vitest, JUnit 5/MockMvc, pytest | Automated verification |
| Deployment | Docker, Compose, Kubernetes, nginx | Packaging and runtime topology |

## System architecture

```mermaid
flowchart TB
  U[Studio user] --> W[React + Vite]
  V[Visitor] --> S[Public showcase]
  W --> API[Spring Boot API + JWT]
  S --> API
  API --> DB[(PostgreSQL / H2)]
  API --> AI[FastAPI AI engine]
  AI --> M[Development models]
  API --> AS[(Upload storage)]
  classDef lux fill:#120d18,stroke:#c9a227,color:#f6e7bd;
  classDef ai fill:#1b1020,stroke:#9b6cff,color:#ede0ff;
  class W,S,API,DB,AS lux; class AI,M ai;
```

## AI styling workflow

```mermaid
sequenceDiagram
  actor D as Designer
  participant UI as Studio UI
  participant API as Backend
  participant AI as AI engine
  D->>UI: Brief, image or palette request
  UI->>API: POST /api/intelligence/...
  API->>AI: Forward request with timeout
  AI-->>API: Result + modelVersion + isDevelopmentData
  API-->>UI: Sanitised result
  UI-->>D: Editorial result card
```

## Fashion recommendation pipeline

```mermaid
flowchart LR
  Context[Season / category / priorities] --> Candidate[Candidate concepts and materials]
  Candidate --> Score[Transparent scoring]
  Score --> Rank[Top-K ranking]
  Rank --> Explain[Rationale + confidence]
  Explain --> Review[Human review]
  Review --> Garment[Garment record]
```

## Actual application screenshots

| Login experience | Public digital runway |
|---|---|
| <img src="./Couture-OS-AI/assets/screenshots/login.png" alt="COUTURE OS AI login screenshot" width="100%" /> | <img src="./Couture-OS-AI/assets/screenshots/public-showroom.png" alt="COUTURE OS AI public showroom screenshot" width="100%" /> |

Screenshots are captured from the running application, not mocked interfaces.

## Project structure

```text
COUTURE-OS-AI/
├── README.md                         This landing page
└── Couture-OS-AI/                    Complete application
    ├── README.md                     Developer handbook
    ├── LICENSE                       MIT, © 2026 N J Bala Manikantan
    ├── frontend/                     React studio
    ├── backend/                      Spring Boot API
    ├── ai-engine/                    FastAPI intelligence
    ├── fashion-intelligence/         Domain capability index
    ├── styling-engine/               Styling scope and status
    ├── recommendation-engine/        Recommendation scope and status
    ├── digital-fashion/              Digital runway scope
    ├── database/                     Database operations index
    ├── integrations/                 Integration matrix
    ├── data/                         Safe sample data
    ├── docs/                         18 technical documents
    ├── assets/                       Original artwork and screenshots
    ├── tests/                        Cross-cutting test index
    ├── scripts/                      Build, test, scan and smoke helpers
    └── infra/k8s/                    Kubernetes manifests
```

## Installation

Prerequisites: Java 21, Node 20+, Python 3.12. Use `npm.cmd` on Windows if script policy blocks `npm.ps1`.

```powershell
git clone https://github.com/Njbalamani/COUTURE-OS-AI.git
cd COUTURE-OS-AI\Couture-OS-AI

cd ai-engine
python -m venv .venv
.\.venv\Scripts\Activate.ps1
python -m pip install -r requirements.txt
python -m uvicorn app.main:app --host 127.0.0.1 --port 8000
```

In a second terminal:

```powershell
cd COUTURE-OS-AI\Couture-OS-AI\backend
.\mvnw.cmd -q -DskipTests package
java -jar target\couture-os-api-1.0.0.jar --spring.profiles.active=h2 --server.port=8080
```

In a third terminal:

```powershell
cd COUTURE-OS-AI\Couture-OS-AI\frontend
npm.cmd install
npm.cmd run dev -- --host 127.0.0.1 --port 5173
```

Open `http://127.0.0.1:5173/login`.

## Environment configuration

Copy `.env.example` and replace placeholders. Production must set a strong `DB_PASSWORD`, a unique 64+ character `JWT_SECRET`, narrowed `CORS_ORIGINS`, `SEED_ENABLED=false` and a persistent `UPLOAD_DIR`.

| Variable | Purpose |
|---|---|
| `DB_URL` / `DB_USER` / `DB_PASSWORD` | PostgreSQL connection |
| `JWT_SECRET` | Token signing |
| `CORS_ORIGINS` | Browser origins |
| `AI_SERVICE_URL` | Internal AI endpoint |
| `UPLOAD_DIR` | Asset storage |
| `SEED_ENABLED` | Demo data seed |

## Complete application commands

```bash
cd Couture-OS-AI
docker compose build
docker compose up -d
docker compose logs -f
docker compose down
```

Compose publishes frontend on `http://localhost:8088` and backend on `http://localhost:8080`. Docker runtime verification requires a running Docker engine.

## API overview

| Surface | Examples |
|---|---|
| Auth | `POST /api/auth/login`, `GET /api/auth/me` |
| Studio | `/api/brands`, `/api/collections`, `/api/garments` |
| Materials | `/api/suppliers`, `/api/fabrics`, `/api/batches`, `/api/inventory` |
| Production | `/api/production/orders`, `/api/production/stages` |
| Intelligence | `/api/intelligence/classify`, `/api/intelligence/palette`, `/api/intelligence/models` |
| Showroom | `GET /api/public/showrooms/{slug}` |
| Health | `GET /actuator/health`, `GET /health` |

Full reference: [API_DOCUMENTATION.md](./Couture-OS-AI/docs/API_DOCUMENTATION.md).

## Testing

```powershell
cd Couture-OS-AI
.\scripts\test-all.ps1
```

Latest verified results in this workspace:

| Suite | Result |
|---|---|
| Frontend Vitest | 1 file, 4 tests passed |
| Backend JUnit/MockMvc | 3 tests passed |
| AI pytest | 7 tests passed |
| Frontend production build | Passed, 661 modules transformed |
| Live smoke | AI ok, login ok, dashboard ok, showroom ok |

Details: [TESTING.md](./Couture-OS-AI/docs/TESTING.md).

## Security and privacy

- JWT bearer authentication and BCrypt password hashing.
- Tenant-scoped repositories and role-based endpoint guards.
- Upload size/content validation; audit logging for privileged actions.
- AI outputs labelled as development data; AI concepts require human approval.
- `.env.example` contains placeholders only; no real credentials are committed.

Read [SECURITY.md](./Couture-OS-AI/SECURITY.md) and [SECURITY_AND_PRIVACY.md](./Couture-OS-AI/docs/SECURITY_AND_PRIVACY.md).

## Deployment guide

See [DEPLOYMENT.md](./Couture-OS-AI/docs/DEPLOYMENT.md) for local H2, PostgreSQL, Docker Compose, Kubernetes and production checklist details.

## Technical documentation navigation

| Document | Link |
|---|---|
| Project overview | [PROJECT_OVERVIEW.md](./Couture-OS-AI/docs/PROJECT_OVERVIEW.md) |
| System architecture | [SYSTEM_ARCHITECTURE.md](./Couture-OS-AI/docs/SYSTEM_ARCHITECTURE.md) |
| Technical architecture | [TECHNICAL_ARCHITECTURE.md](./Couture-OS-AI/docs/TECHNICAL_ARCHITECTURE.md) |
| Database design | [DATABASE_DESIGN.md](./Couture-OS-AI/docs/DATABASE_DESIGN.md) |
| API documentation | [API_DOCUMENTATION.md](./Couture-OS-AI/docs/API_DOCUMENTATION.md) |
| AI/ML architecture | [AI_ML_ARCHITECTURE.md](./Couture-OS-AI/docs/AI_ML_ARCHITECTURE.md) |
| Fashion intelligence | [FASHION_INTELLIGENCE.md](./Couture-OS-AI/docs/FASHION_INTELLIGENCE.md) |
| Digital styling | [DIGITAL_STYLING.md](./Couture-OS-AI/docs/DIGITAL_STYLING.md) |
| Recommendation engine | [STYLE_RECOMMENDATION_ENGINE.md](./Couture-OS-AI/docs/STYLE_RECOMMENDATION_ENGINE.md) |
| User experience | [USER_EXPERIENCE.md](./Couture-OS-AI/docs/USER_EXPERIENCE.md) |
| Troubleshooting | [TROUBLESHOOTING.md](./Couture-OS-AI/docs/TROUBLESHOOTING.md) |
| Full index | [docs/README.md](./Couture-OS-AI/docs/README.md) |

## Future roadmap

1. Consent-based style profiles and personalised ranking.
2. Outfit generation with explicit fit and occasion controls.
3. Licensed production datasets, offline training and model registry.
4. Visual similarity over learned embeddings and real product images.
5. Marketplace, cart and checkout integrations with PCI-aware payment handling.
6. CI security scanning, rate limiting and production observability.

## Contribution guidelines

Contributions are welcome. Read [CONTRIBUTING.md](./Couture-OS-AI/CONTRIBUTING.md). Keep the dedicated project folder intact, add tests, document only real behaviour and never commit private imagery or credentials.

## License and author

MIT License. Copyright (c) 2026 **N J Bala Manikantan**.  
GitHub: [Njbalamani](https://github.com/Njbalamani)

> Original artwork, original characters, original code. Haute couture meets intelligent engineering.
