<div align="center">

<img src="./assets/branding/monogram.svg" alt="COUTURE OS AI monogram" width="120" />
<img src="./assets/branding/hero-banner.svg" alt="COUTURE OS AI banner" width="100%" />

# COUTURE OS AI — Developer Handbook

**Premium fashion operating system · backend · AI engine · digital couture · operations**

[Application root](./README.md) · [Technical documentation](./docs/README.md) · [Tests](./docs/TESTING.md) · [Deployment](./docs/DEPLOYMENT.md)

</div>

---

## 1. Detailed project overview

COUTURE OS AI is a layered monorepo containing a React 19 studio, a Spring Boot 3.4 tenant-aware API, a FastAPI fashion intelligence service, a Flyway/PostgreSQL schema, a stylised React Three Fiber runway, tests, documentation and deployment manifests.

This document is the developer handbook for the code in this folder. The repository root README is the brand landing page; this file explains how the system is built, configured, tested and maintained.

## 2. Problem statement

Fashion studios lose context when creative, material, production and presentation data live in separate tools. A designer may know the silhouette but not the batch traceability; a producer may know the order but not the revision intent; a brand manager may publish a showroom without a clear audit trail. This system joins those records through a tenant-scoped relational model and an explainable AI boundary.

## 3. Objectives and scope

- Unify collection, garment, material, supplier, production, sustainability and showroom records.
- Preserve tenant isolation from authentication through repositories and public projections.
- Provide AI assistance with explicit provenance, confidence and human approval.
- Deliver a premium, responsive UI with original anime-inspired visual assets.
- Keep every capability documented as implemented, configured, planned or not implemented.
- Provide repeatable local, container and Kubernetes workflows.

In scope: studio management, internal product lifecycle, development AI intelligence, digital showroom. Out of scope: checkout, payments, live market scraping, physical cloth simulation and personal style learning.

## 4. Complete system architecture

```mermaid
flowchart TB
  Browser --> Vite[React + Vite]
  Browser --> Public[Public showcase route]
  Vite --> API[Spring Boot API]
  Public --> API
  API --> Sec[JWT + TenantContext]
  Sec --> Domain[Domain services]
  Domain --> JPA[JPA repositories]
  JPA --> PG[(PostgreSQL / H2)]
  Domain --> Files[(Upload storage)]
  Domain --> Gateway[AI gateway]
  Gateway --> AI[FastAPI engine]
  AI --> Models[Development models]
```

Service boundaries and sequence diagrams are in [SYSTEM_ARCHITECTURE.md](./docs/SYSTEM_ARCHITECTURE.md).

## 5. Frontend architecture

`frontend/src/`

| Area | Files | Responsibility |
|---|---|---|
| Bootstrap | `main.tsx`, `App.tsx` | React root and routes |
| Auth | `state/AuthContext.tsx` | Session persistence and login |
| API | `api/client.ts`, `api/types.ts` | Fetch wrapper and typed models |
| Hooks | `hooks/useApi.ts` | Loading/error/data state |
| UI kit | `components/ui.tsx`, `components/Layout.tsx` | Shared cards, alerts, navigation |
| Pages | `pages/*.tsx` | Eleven studio screens |
| 3D | `three/garmentScene.tsx` | Garment forms, materials, runway |
| Helpers | `lib/format.ts`, `lib/looks.ts` | Formatting and look mapping |
| Styling | `styles.css` | Luxury design system |

```mermaid
flowchart LR
  AuthContext --> App
  App --> Routes
  Routes --> Layout
  Layout --> Pages
  Pages --> Client
  Client --> Types
  Pages --> UI
  Pages --> Scene
```

## 6. Backend architecture

`backend/src/main/java/com/coutureos/`

| Package | Responsibility |
|---|---|
| `config` | SecurityConfig, AppProperties, DataSeeder, OpenAPI |
| `security` | JWT filter/service, TenantContext |
| `domain` | 23 JPA entities and enums |
| `repository` | 21 tenant-aware repositories |
| `service` | AuthService, AuditService, AiService |
| `web` | 12 REST controllers |
| `common` | API exceptions and handler |

Controllers validate input, set or read tenant context, call repositories/services and write audit records. Method-level `@PreAuthorize` enforces roles; the UI is not the security boundary.

## 7. AI/ML architecture

`ai-engine/app/`

| File | Responsibility |
|---|---|
| `main.py` | FastAPI routes and error mapping |
| `features.py` | Decode, 9-feature vector, colours, palettes |
| `models.py` | ModelRegistry and deterministic engines |
| `development_data.py` | Synthetic dataset, trends, materials, similarity catalogue |
| `schemas.py` | Pydantic request contracts |

Startup trains a scikit-learn category/silhouette model and an optional PyTorch MLP on `2026.1-dev` synthetic data. The service exposes health, models, classification, similarity, trends, design, palette, forecast and material endpoints. See [AI_ML_ARCHITECTURE.md](./docs/AI_ML_ARCHITECTURE.md).

## 8. Fashion intelligence architecture

Fashion intelligence is delivered by the AI engine and orchestrated through `IntelligenceController`. It covers classification, colour extraction, palette profiles, synthetic trend signals, demand forecasts and transparent material scoring. It does not scrape markets or use a production image index.

```mermaid
flowchart LR
  Input[Image or brief] --> Features
  Features --> Classify
  Features --> Similar
  Brief[Season + priorities] --> Trends
  Brief --> Materials
  Classify --> Envelope[JSON + provenance]
  Similar --> Envelope
  Trends --> Envelope
  Materials --> Envelope
```

## 9. Digital styling architecture

Styling support is implemented as concept, palette and material assistance. Designers review the output and compose garments through components. There is no persisted style profile, wardrobe or outfit entity. Human review is enforced for `AI_CONCEPT` → approval. See [DIGITAL_STYLING.md](./docs/DIGITAL_STYLING.md).

## 10. Recommendation engine

Implemented engines are deterministic and explainable: design templates, HSL palettes, weighted material scores, trend index, OLS demand forecast and palette cosine similarity. Collaborative filtering, outfit ranking and feedback learning are planned. See [STYLE_RECOMMENDATION_ENGINE.md](./docs/STYLE_RECOMMENDATION_ENGINE.md).

## 11. Database architecture

PostgreSQL 16 is the production database. Flyway applies `V1__initial_schema.sql`; Hibernate validates it after migration. H2 runs with `create-drop` for local/tests and Flyway disabled. All studio tables carry `tenant_id`. Full field-level documentation is in [DATABASE_DESIGN.md](./docs/DATABASE_DESIGN.md).

```mermaid
erDiagram
  TENANT ||--o{ USER_ACCOUNT : has
  FASHION_BRAND ||--o{ COLLECTION : owns
  COLLECTION ||--o{ GARMENT : includes
  GARMENT ||--o{ GARMENT_COMPONENT : uses
  SUPPLIER ||--o{ FABRIC : supplies
  FABRIC ||--o{ MATERIAL_BATCH : ships
  GARMENT ||--o{ PRODUCTION_ORDER : produces
  COLLECTION ||--o{ VIRTUAL_SHOWROOM : stages
```

## 12. API documentation

Complete endpoint reference: [API_DOCUMENTATION.md](./docs/API_DOCUMENTATION.md).

Quick reference:

| Group | Representative endpoints |
|---|---|
| Auth | `POST /api/auth/login`, `GET /api/auth/me` |
| Analytics | `GET /api/analytics/dashboard` |
| Studio | `/api/brands`, `/api/collections`, `/api/garments` |
| Materials | `/api/suppliers`, `/api/fabrics`, `/api/batches`, `/api/inventory` |
| Production | `/api/production/orders`, `/api/production/stages/{id}/status` |
| Intelligence | `/api/intelligence/classify`, `/api/intelligence/models` |
| Showroom | `/api/showrooms`, `/api/public/showrooms/{slug}` |
| Assets | `/api/assets/upload`, `/api/assets/{id}/download` |
| Audit | `GET /api/audit` |

## 13. Authentication and authorization

Login: `tenantSlug`, `email`, `password`. The backend verifies BCrypt, issues a signed JWT and returns a safe user object. Roles: `BRAND_MANAGER`, `DESIGNER`, `MANUFACTURER`, `SUSTAINABILITY_OFFICER`, `ANALYST`, `VIEWER`. Protected routes redirect to `/login` when no session exists.

## 14. Fashion catalogue management

Catalogue hierarchy: tenant → brand → collection → garment → components/revisions/assets. Fabric is attached through components and linked to suppliers, batches and inventory. SKUs are unique per tenant. Garment status follows a declared state graph and AI concepts require a reviewer note before approval.

## 15. User profile and preference management

Stored: email, full name, role, active flag and tenant. Password hashes are never serialised. **No style preferences, body measurements or personal imagery are stored.** This is intentional: personalisation would require consent, retention and deletion controls.

## 16. Style recommendation workflows

A designer submits season/category/palette/notes. The backend forwards the request to `/v1/design/recommend`; the AI returns three concept-only recommendations with rationale. The designer reviews, adjusts and persists a garment. There is no cross-session preference learning.

## 17. Outfit generation

**Not implemented.** No outfit entity, wardrobe ownership, occasion model or outfit generation endpoint exists. Any future implementation must be labelled clearly and evaluated with human review.

## 18. Clothing classification

`POST /v1/classify/image` accepts a base64 image/data URI, validates size and decode, extracts nine features plus dominant colours, and returns category, silhouette, confidence, top-3 distribution, style tags and an explanation. Model version and development-data flags are included.

## 19. Image processing

Implemented in `ai-engine/app/features.py` using Pillow, NumPy and optional OpenCV Canny. Limits: 12 MB AI payload, 16×16 minimum, Spring multipart 25 MB, application image limit 15 MB, model limit 25 MB. Unsupported images return `400`. No images are persisted by the AI engine.

## 20. Fashion discovery and search

Implemented: collection-scoped garment listing, status/lifecycle views, client-side audit filtering, production eligibility filtering and material/batch summaries. Not implemented: full-text search, Elasticsearch, learned visual search or marketplace discovery.

## 21. Product management

Product management means the internal studio lifecycle: collection, garment, sample, material inventory, production order, ordered stages, inspections and sustainability records. See [PRODUCT_MANAGEMENT.md](./docs/PRODUCT_MANAGEMENT.md).

## 22. Shopping and cart workflows

**Not implemented.** There is no cart, checkout, shipping, tax, payment or customer order workflow. The public showroom is presentation-only.

## 23. Personalization architecture

```mermaid
flowchart LR
  Request[Explicit request context] --> Rules[Deterministic ranking]
  Rules --> Result[Explainable recommendation]
  History[Consent-based preference store] -.planned.-> Ranker[Future personalised ranker]
  Ranker -.planned.-> Result
```

Only explicit request context is used today. The planned path is shown as future architecture, not as implemented behaviour.

## 24. Digital fashion capabilities

`frontend/src/three/garmentScene.tsx` provides procedural dress forms, garment parts, fabric looks, hotspots, pedestal, runway, GLB loading and orbit controls. Public route `/showcase/:slug` renders published showrooms. This is stylised, not cloth physics. See [DIGITAL_FASHION.md](./docs/DIGITAL_FASHION.md).

## 25. Fashion analytics

`AnalyticsController` computes tenant-scoped summary counts, garment status distributions, production status, collection progress, sustainability totals and recent trends. Sustainability analytics compute recovered mass, CO2 savings, disposed mass and circularity percentage.

## 26. Notifications and alerts

**Not implemented.** There is no email, SMS or push notification service. The UI uses inline `ErrorAlert` and `OkAlert` components for request feedback.

## 27. Data validation

- Jakarta Bean Validation on backend request records.
- Pydantic request schemas in AI.
- Enum parsing for statuses with controlled `400` errors.
- SKU duplicate checks per tenant.
- Tenant ownership checks for referenced entities.
- Image/base64 validation in the AI engine.

## 28. Error handling

`common/ApiException` and the global handler translate domain errors into structured responses: 400 validation/bad request, 401 unauthenticated, 403 forbidden, 404 not found, 409 conflict, 500 unexpected. The AI service maps invalid images to `400` and dependency failures to controlled errors. Frontend `useApi` surfaces messages in alerts with retry actions.

## 29. Logging and monitoring

SLF4J logs backend startup and seeding. Audit records capture actor, action, entity, details and IP for privileged changes. Actuator exposes `health`, `info` and `metrics`. Redis health is disabled because it is not critical. AI `/health` reports model version. Production monitoring, tracing and alerting are future work.

## 30. Complete installation guide

Prerequisites: JDK 21, Node 20+, Python 3.12. Optional: Docker/Compose, kubectl.

```powershell
git clone https://github.com/Njbalamani/COUTURE-OS-AI.git
cd COUTURE-OS-AI\Couture-OS-AI

cd ai-engine
python -m venv .venv
.\.venv\Scripts\Activate.ps1
python -m pip install -r requirements.txt
cd ..

cd backend
.\mvnw.cmd -q -DskipTests package
cd ..

cd frontend
npm.cmd install
cd ..
```

Run each service as shown in section 32.

## 31. Environment configuration

`.env.example` provides placeholders only.

| Variable | Development default | Production guidance |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/coutureos` | Managed PostgreSQL URL |
| `DB_USER` | `couture` | Least-privilege user |
| `DB_PASSWORD` | placeholder | Secret manager |
| `JWT_SECRET` | placeholder | Unique 64+ random chars |
| `CORS_ORIGINS` | localhost origins | Exact HTTPS origins |
| `AI_SERVICE_URL` | `http://localhost:8000` | Private service URL |
| `UPLOAD_DIR` | `./uploads` | Persistent object/PVC path |
| `SEED_ENABLED` | `true` | `false` |

## 32. Development commands

Terminal 1 — AI:

```powershell
cd ai-engine
python -m uvicorn app.main:app --host 127.0.0.1 --port 8000
```

Terminal 2 — backend H2:

```powershell
cd backend
java -jar target\couture-os-api-1.0.0.jar --spring.profiles.active=h2 --server.port=8080 --app.uploads.dir=.\uploads
```

Terminal 3 — frontend:

```powershell
cd frontend
npm.cmd run dev -- --host 127.0.0.1 --port 5173
```

Demo login: tenant `maison-aurelia`, `admin@coutureos.ai`, password `Couture#2026`.

## 33. Production commands

```bash
cd Couture-OS-AI
docker compose build
docker compose up -d
docker compose logs -f
docker compose down
```

Backend production runs the default PostgreSQL profile with Flyway enabled. Public frontend is served by nginx on port 8088 and proxies `/api` to the backend.

## 34. Database initialization

Local H2 needs no setup. PostgreSQL:

```powershell
docker compose up -d postgres
```

Then start the backend with `DB_URL`, `DB_USER` and `DB_PASSWORD` set. Flyway applies the migration and the demo seeder runs only when `SEED_ENABLED=true` and the demo tenant does not exist.

## 35. AI model setup

Install `ai-engine/requirements.txt` and start the service. The model registry trains at startup from synthetic development data; there is no separate download. For production, move training offline, persist artefacts, add evaluation and replace the development dataset with licensed data. See [AI_ML_ARCHITECTURE.md](./docs/AI_ML_ARCHITECTURE.md).

## 36. External integration setup

Internal integrations: browser → backend REST/JWT, backend → AI HTTP, frontend/backend uploads, JPA → database, optional Redis config. External marketplace/payment/trend providers are not implemented. See [integrations/README.md](./integrations/README.md).

## 37. Testing commands

```powershell
cd frontend
npm.cmd test -- --run
npm.cmd run build
cd ..\backend
.\mvnw.cmd test
cd ..\ai-engine
python -m pytest -q
cd ..
powershell -ExecutionPolicy Bypass -File .\scripts\smoke-test.ps1
powershell -ExecutionPolicy Bypass -File .\scripts\check-no-secrets.ps1
```

Actual results: 4 frontend tests, 3 backend tests and 7 AI tests passed; production build passed; live smoke passed. Full details: [TESTING.md](./docs/TESTING.md).

## 38. Deployment instructions

Local, Compose, Kubernetes, image build, health checks, rollback and production checklist: [DEPLOYMENT.md](./docs/DEPLOYMENT.md). Kubernetes manifests are in `infra/k8s/couture-os.yaml`; replace placeholder images and secrets before applying.

## 39. Complete directory structure

```text
Couture-OS-AI/
├── ai-engine/                  FastAPI service
├── backend/                    Spring Boot API + Flyway
├── frontend/                   React/Vite studio
├── fashion-intelligence/       Capability index
├── styling-engine/             Styling boundary
├── recommendation-engine/      Recommendation boundary
├── digital-fashion/            Digital runway boundary
├── database/                   Database operations index
├── integrations/               Integration matrix
├── data/                       Safe samples and dataset policy
├── docs/                       18 technical documents
├── assets/                     Original SVG art and screenshots
├── tests/                      Cross-cutting test index
├── scripts/                    Automation helpers
├── infra/k8s/                  Kubernetes manifests
├── docker-compose.yml
├── .env.example
├── .gitignore
├── CHANGELOG.md
├── CONTRIBUTING.md
├── LICENSE
├── README.md
└── SECURITY.md
```

## 40. Troubleshooting

See [TROUBLESHOOTING.md](./docs/TROUBLESHOOTING.md) for npm policy, Maven wrapper, Flyway, H2 reserved words, JWT/CORS, AI image validation, Docker and Kubernetes issues.

## 41. Future roadmap

Consent-based style profiles, outfit generation, learned embeddings, licensed production data, offline training/model registry, marketplace and checkout, CI security scans, rate limiting, observability and accessibility certification.

## 42. Contribution guidelines

Read [CONTRIBUTING.md](./CONTRIBUTING.md). Keep the application inside this folder, add tests, use conventional commits, document actual behaviour, and never commit credentials or private imagery.

## 43. License and author information

MIT License. Copyright (c) 2026 **N J Bala Manikantan**. GitHub: [Njbalamani](https://github.com/Njbalamani).

> Original fashion technology, original artwork and original engineering. No copyrighted characters, unlicensed runway imagery or private user data are included.
