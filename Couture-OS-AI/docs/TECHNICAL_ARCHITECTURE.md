# Technical Architecture

## Stack

| Layer | Technology | Responsibility |
|---|---|---|
| Frontend | React 19, TypeScript, Vite 6 | Studio UI, routing, forms, session state |
| 3D experience | three.js, React Three Fiber, drei | Stylised garments, runway, GLB loading |
| Styling | Hand-authored CSS | Obsidian/gold editorial visual system |
| Backend | Java 21, Spring Boot 3.4, Spring Security | Auth, tenancy, domain services, persistence |
| Persistence | Spring Data JPA, Hibernate, PostgreSQL 16 | Relational studio data |
| Development database | H2 in PostgreSQL mode | Zero-install local profile |
| Migrations | Flyway | Versioned PostgreSQL schema |
| AI engine | Python 3.12, FastAPI, NumPy, scikit-learn, PyTorch, OpenCV | Feature extraction and model inference |
| Tests | Vitest, JUnit 5/MockMvc, pytest | Frontend, backend and AI contracts |
| Deployment | Docker, Compose, Kubernetes, nginx | Packaging and runtime topology |
| Documentation | Markdown, Mermaid, SVG | Technical and editorial presentation |

## Repository layout

```text
Couture-OS-AI/
├── frontend/               React application
├── backend/                Spring Boot API and Flyway migrations
├── ai-engine/              FastAPI intelligence service
├── fashion-intelligence/   Domain capability index
├── styling-engine/         Styling scope and status
├── recommendation-engine/  Recommendation scope and status
├── digital-fashion/        Digital runway scope and status
├── database/               Database operations index
├── integrations/           Internal and planned integration matrix
├── data/                   Safe sample data and dataset policy
├── docs/                   Technical library
├── assets/                 Original artwork and screenshots
├── tests/                  Cross-cutting test index
├── scripts/                Build, test, scan, screenshot and smoke helpers
├── infra/k8s/              Kubernetes manifests
├── docker-compose.yml      Full local container stack
├── LICENSE
├── SECURITY.md
├── CONTRIBUTING.md
└── CHANGELOG.md
```

## Frontend architecture

```mermaid
flowchart TB
  main[main.tsx] --> App[App.tsx]
  App --> Auth[AuthContext]
  App --> Router[react-router-dom]
  Router --> Login
  Router --> Protected[ProtectedLayout]
  Protected --> Layout
  Layout --> Pages
  Pages --> Client[api/client.ts]
  Pages --> UI[components/ui.tsx]
  Pages --> Scene[three/garmentScene.tsx]
  Client --> Types[api/types.ts]
  Auth --> Storage[localStorage session]
```

- **State:** `AuthContext` owns the session and token; local storage persists it across reloads.
- **Routing:** `/login`, `/`, `/studio`, `/garment-studio`, `/intelligence`, `/textiles`, `/manufacturing`, `/sustainability`, `/showroom`, `/audit`, `/showcase/:slug`.
- **API client:** central fetch wrapper adds JSON headers and bearer token, normalises errors, and exposes typed calls.
- **Components:** `ui.tsx` provides badges, alerts, page headers, stat cards, empty states, bar lists and swatches. `Layout.tsx` owns grouped navigation.
- **3D:** `garmentScene.tsx` builds a procedural dress form, garment parts, fabric looks, hotspots, pedestal, runway and GLB model. It is stylised, not physical cloth simulation.
- **Visual system:** `styles.css` defines the obsidian/gold/rose theme, editorial typography, cards, tables, forms and responsive layouts.

## Backend architecture

```mermaid
flowchart LR
  Filter[JwtAuthenticationFilter] --> Ctrl[Controllers]
  Ctrl --> Services
  Ctrl --> Repos[JPA repositories]
  Services --> Repos
  Repos --> DB[(Database)]
  Ctrl --> Audit
  Ctrl --> AiGateway
  Config[SecurityConfig + AppProperties] --> Filter
  Tenant[TenantContext] --> Repos
```

| Package | Responsibility |
|---|---|
| `config` | Security, CORS, app properties, seeding, OpenAPI |
| `security` | JWT filter/service and tenant context |
| `domain` | 23 JPA entities and enums |
| `repository` | Tenant-aware Spring Data repositories |
| `service` | Authentication, audit and AI gateway |
| `web` | REST controllers and request validation |
| `common` | API exceptions and global error handling |

### Request conventions

- Controllers are thin; validation uses Jakarta Bean Validation.
- Tenant id comes from the authenticated principal, never from a request body.
- Repositories use `findByIdAndTenantId` or tenant-filtered queries.
- Audit records are written for privileged changes.
- AI calls are wrapped by `AiService` with timeout and error translation.

## AI architecture

```mermaid
flowchart LR
  Image[Base64 image] --> Decode[Validate and decode]
  Decode --> Features[Colour / saturation / edge features]
  Features --> Category[Category classifier]
  Features --> Silhouette[Silhouette classifier]
  Text[Season / category / priorities] --> Rules[Deterministic engines]
  Category --> Response[JSON + metadata]
  Silhouette --> Response
  Rules --> Response
  Response --> Envelope[dataset + modelVersion + isDevelopmentData]
```

- `ModelRegistry` trains at startup on synthetic data: scikit-learn category model and a PyTorch MLP when available.
- Image handling rejects malformed base64 and unsupported images.
- Similarity uses cosine ranking over a development palette catalogue.
- All outputs include provenance metadata; no model is presented as production-grade.

## Database architecture

PostgreSQL is canonical for production. Flyway owns schema changes. H2 is for fast local/test runs and uses Hibernate `create-drop`, so it does not exercise Flyway. All tenant-owned tables include `tenant_id`; details are in `DATABASE_DESIGN.md`.

## Integrations

| Integration | Actual implementation |
|---|---|
| Backend → AI | HTTP JSON using `app.ai.base-url` |
| Browser → backend | REST JSON with JWT |
| Upload | Multipart to backend, metadata in DB, bytes on local/PVC storage |
| Redis | Configured for Spring Data Redis; not on the critical path |
| External retail/payment/trend APIs | Not implemented |

## Configuration precedence

Spring resolves environment variables over `application.yml` defaults. Important variables: `DB_URL`, `DB_USER`, `DB_PASSWORD`, `JWT_SECRET`, `CORS_ORIGINS`, `AI_SERVICE_URL`, `UPLOAD_DIR`, `SEED_ENABLED`. Never commit real values.

## Error handling and logging

- Global exception handling returns structured JSON with appropriate status codes.
- AI failures are translated into controlled API errors.
- Audit logs record sensitive business actions.
- Backend logs use SLF4J at INFO for `com.coutureos`.
- Frontend displays retryable error alerts rather than silent failures.

## Build and packaging

- Frontend: `npm.cmd run build` → `frontend/dist`.
- Backend: `backend\mvnw.cmd package` → executable jar in `backend/target`.
- AI: Python dependencies from `ai-engine/requirements.txt`.
- Containers: one Dockerfile per service plus nginx for frontend.
- Compose: PostgreSQL, Redis, AI, backend, frontend.
- Kubernetes: manifests in `infra/k8s/couture-os.yaml`.

## Design decisions

1. **Monorepo with service separation** keeps frontend, API and AI contracts visible together.
2. **JWT rather than server sessions** simplifies static frontend hosting and API testing.
3. **Explicit tenant context** prevents accidental unscoped queries.
4. **Flyway for production, H2 for development** gives reproducibility without blocking local work.
5. **Synthetic AI data** demonstrates the architecture without misusing licensed fashion imagery.
6. **Human review gate** keeps AI as an assistant, not an authority.
