# System Architecture

## 1. High-level system

```mermaid
flowchart TB
  subgraph Experience
    UI[React 19 + TypeScript + Vite]
    R3F[React Three Fiber showroom]
  end
  subgraph Application
    API[Spring Boot 3.4 API]
    SEC[JWT security + tenant context]
    SVC[Domain services]
  end
  subgraph Intelligence
    AI[FastAPI AI engine]
    MODELS[Classification + ranking models]
  end
  subgraph Persistence
    PG[(PostgreSQL 16)]
    H2[(H2 development profile)]
    FS[(Upload storage)]
  end
  UI --> API
  R3F --> UI
  API --> SEC --> SVC
  SVC --> PG
  SVC -.H2 profile.-> H2
  API --> AI --> MODELS
  SVC --> FS
  classDef ui fill:#120d18,stroke:#c9a227,color:#f6e7bd;
  classDef api fill:#0f1724,stroke:#7f9ccf,color:#e7efff;
  classDef ai fill:#1b1020,stroke:#9b6cff,color:#ede0ff;
  classDef db fill:#101510,stroke:#8fbf8f,color:#e9f7e9;
  class UI,R3F ui; class API,SEC,SVC api; class AI,MODELS ai; class PG,H2,FS db;
```

## 2. Detailed technical architecture

```mermaid
flowchart LR
  Browser --> Nginx
  Nginx --> ViteBundle[Frontend static bundle]
  Nginx -->|/api| Spring
  Spring --> Auth[AuthController + JwtService]
  Spring --> Web[Domain controllers]
  Web --> Services
  Services --> Repositories
  Repositories --> PostgreSQL
  Web --> AiGateway
  AiGateway --> FastAPI
  FastAPI --> Registry[ModelRegistry]
  Services --> Uploads[Asset storage]
  Spring --> Actuator[Health + metrics]
  Spring --> Redis[(Redis config)]
```

The frontend is a static single-page application. In development Vite proxies `/api` to `127.0.0.1:8080`. In production nginx serves `dist/` and proxies `/api` to the backend service.

## 3. Application component diagram

```mermaid
flowchart TB
  subgraph Frontend
    AuthUI[Auth context]
    Pages[11 pages]
    Client[API client]
    Scene[3D garment scene]
  end
  subgraph Backend
    AuthC[Auth]
    BrandC[Brand + designers]
    GarmentC[Garments + revisions]
    MaterialC[Fabrics + inventory]
    ProdC[Production + quality]
    IntelC[Intelligence facade]
    ShowC[Showrooms]
    AuditC[Audit]
    AnalyticsC[Analytics]
  end
  subgraph AI
    Classify[Classification]
    Similar[Similarity]
    Trends[Trends + palettes]
    Recommend[Design + material + demand]
  end
  AuthUI --> AuthC
  Pages --> Client --> AuthC
  Client --> BrandC
  Client --> GarmentC
  Client --> MaterialC
  Client --> ProdC
  Client --> IntelC
  Client --> ShowC
  Client --> AuditC
  Client --> AnalyticsC
  Scene --> Pages
  IntelC --> Classify
  IntelC --> Similar
  IntelC --> Trends
  IntelC --> Recommend
```

## 4. Data flow

```mermaid
flowchart LR
  Input[Designer input or upload] --> Validate[Spring validation]
  Validate --> Scope[Tenant context]
  Scope --> Persist[JPA repository]
  Persist --> DB[(Database)]
  Scope --> AIReq[AI request]
  AIReq --> AIResponse[Model response + metadata]
  AIResponse --> Review[Human review if AI concept]
  Review --> Persist
  DB --> Analytics[Dashboard aggregate]
  DB --> Showroom[Published showroom projection]
```

## 5. Use case diagram

```mermaid
flowchart LR
  Designer([Designer])
  Manager([Brand manager])
  Maker([Manufacturer])
  Sustain([Sustainability officer])
  Analyst([Analyst])
  Visitor([Visitor])
  Designer --> ManageGarments[Manage garments and revisions]
  Designer --> UseAI[Request AI concepts and palettes]
  Manager --> Approve[Approve AI concepts]
  Manager --> Publish[Publish showroom]
  Maker --> Orders[Plan production and inspect quality]
  Sustain --> Records[Log recovery and CO2 savings]
  Analyst --> ReadAnalytics[Read analytics]
  Visitor --> ViewShowroom[View published showroom]
  Approve -.requires reviewer note.-> UseAI
```

## 6. Sequence: authenticated intelligence request

```mermaid
sequenceDiagram
  actor D as Designer
  participant W as Web app
  participant B as Backend
  participant S as Security filter
  participant A as AI engine
  D->>W: Submit image / request
  W->>B: POST /api/intelligence/...
  B->>S: Validate JWT and tenant
  S-->>B: Authenticated principal
  B->>A: POST /v1/...
  A-->>B: Result + modelVersion + isDevelopmentData
  B-->>W: Sanitised response
  W-->>D: Editorial result card
```

## 7. Database ER overview

```mermaid
erDiagram
  TENANT ||--o{ USER_ACCOUNT : owns
  TENANT ||--o{ FASHION_BRAND : owns
  FASHION_BRAND ||--o{ COLLECTION : presents
  FASHION_BRAND ||--o{ DESIGNER : employs
  COLLECTION ||--o{ GARMENT : contains
  DESIGNER ||--o{ GARMENT : designs
  GARMENT ||--o{ GARMENT_COMPONENT : uses
  GARMENT ||--o{ DESIGN_REVISION : evolves
  SUPPLIER ||--o{ FABRIC : supplies
  FABRIC ||--o{ MATERIAL_BATCH : arrives_in
  FABRIC ||--o{ GARMENT_COMPONENT : selected_for
  GARMENT ||--o{ PRODUCTION_ORDER : produced_by
  PRODUCTION_ORDER ||--o{ PRODUCTION_STAGE : passes_through
  PRODUCTION_ORDER ||--o{ QUALITY_INSPECTION : inspected_by
  COLLECTION ||--o{ VIRTUAL_SHOWROOM : staged_in
  GARMENT ||--o{ SUSTAINABILITY_RECORD : measured_by
```

The full schema is in `docs/DATABASE_DESIGN.md`.

## 8. Frontend ↔ backend communication

```mermaid
sequenceDiagram
  participant V as Vite/nginx
  participant API as Spring Boot
  participant DB as Database
  V->>API: GET /api/analytics/dashboard with Bearer token
  API->>API: JwtAuthenticationFilter
  API->>API: TenantContext.set(tenantId)
  API->>DB: Tenant-scoped query
  DB-->>API: Aggregates
  API-->>V: JSON response
  Note over API: CORS allows configured origins only
```

| Development | Production container |
|---|---|
| Browser → `http://127.0.0.1:5173` | Browser → `http://localhost:8088` |
| Vite proxy `/api` → `http://127.0.0.1:8080` | nginx proxy `/api` → backend service |
| AI direct from backend → `http://127.0.0.1:8000` | AI → `http://ai-engine:8000` |

## 9. Deployment architecture

```mermaid
flowchart TB
  subgraph Host or cluster
    FE[Frontend container / nginx]
    BE[Backend container]
    AI[AI container]
    PG[(PostgreSQL)]
    RD[(Redis)]
    VOL[(Uploads PVC)]
  end
  Internet[User browser] --> FE
  FE -->|/api| BE
  BE --> PG
  BE --> AI
  BE --> RD
  BE --> VOL
```

Kubernetes resources are in `infra/k8s/couture-os.yaml`: namespace, ConfigMap, Secret, PostgreSQL StatefulSet, Redis, AI deployment, backend deployment, frontend deployment, services, PVCs and ingress. Runtime verification is pending a working Docker engine.

## 10. API request workflow

```mermaid
flowchart LR
  R[HTTP request] --> CORS{CORS allowed?}
  CORS -- no --> Reject[Reject]
  CORS -- yes --> JWT{JWT valid?}
  JWT -- no --> Unauthorized[401]
  JWT -- yes --> Tenant{Tenant present?}
  Tenant -- no --> Forbidden[403/401]
  Tenant -- yes --> Validate{Payload valid?}
  Validate -- no --> Bad[400]
  Validate -- yes --> Service[Domain service]
  Service --> Result[200/201 response]
  Service --> Errors[Global error handler]
```

## Service boundaries

| Boundary | Owns | Does not own |
|---|---|---|
| Frontend | Presentation, session storage, API orchestration | Business rules, tenant decisions |
| Backend | Auth, tenancy, domain rules, persistence, audit | Model training |
| AI engine | Feature extraction, model inference, ranking | User identity, tenant storage, pricing |
| PostgreSQL | Durable studio records | File blobs and model artefacts |
| Upload storage | Asset binaries | Asset ownership rules (backend owns metadata) |

## Failure modes

- **AI unavailable:** backend intelligence calls fail with a controlled error; studio CRUD remains usable.
- **Database unavailable:** backend health fails; no partial persistence is promised.
- **Invalid upload:** multipart/type checks reject the request before persistence.
- **Expired JWT:** frontend redirects to login.
- **Cross-tenant identifier:** repository scoping prevents access; audit records privileged actions.
