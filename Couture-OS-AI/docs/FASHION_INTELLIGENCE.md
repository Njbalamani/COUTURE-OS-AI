# Fashion Intelligence

## Purpose

Fashion intelligence turns studio records and images into editorial signals: what a garment resembles, which colours dominate, which materials fit a brief, how a season is moving and what the atelier might design next. It is decision support, not an autonomous creative director.

## Data ingestion

```mermaid
flowchart LR
  Upload[Image upload] --> Backend[Spring Boot validation]
  Backend --> AI[FastAPI feature extraction]
  Browser[Studio form input] --> Backend
  Backend --> DB[(Tenant records)]
  AI --> Response[Intelligence response]
  Response --> UI[Editorial workspace]
  DB --> UI
```

Actual inputs:

1. Collection, garment, fabric and supplier records created through the backend API.
2. Images uploaded as multipart assets or sent as base64 to intelligence endpoints.
3. Season, region, category, priorities and palette hints from the user.
4. Synthetic development trend/material indexes inside the AI engine.

## Catalogue management workflow

```mermaid
flowchart TB
  Brand[Brand] --> Collection
  Collection --> Garment
  Designer --> Garment
  Garment --> Component
  Fabric --> Component
  Supplier --> Fabric
  Fabric --> Batch
  Fabric --> Inventory
  Garment --> Production
  Garment --> Sustainability
  Collection --> Showroom
```

The catalogue is relational and tenant-scoped. The garment is the central editorial object; materials, production and sustainability attach to it.

## Clothing discovery workflow

```mermaid
flowchart LR
  Login --> Dashboard
  Dashboard --> Collections
  Collections --> Garments
  Garments --> Filter[Status / collection filters in UI]
  Garments --> Detail[Garment detail]
  Detail --> Components
  Detail --> Revisions
  Detail --> Lifecycle
  Detail --> AI[Classify / similarity]
```

Implemented discovery is primarily collection-scoped listing and client-side filtering of loaded records. There is no full-text search index, vector image search or marketplace discovery in v1.

## Style preference collection

```mermaid
flowchart LR
  User[User] --> Profile[Auth profile]
  Profile --> Role[Role and tenant]
  Role --> Studio[Authorised workspace]
  User -.planned.-> Preferences[Style preference profile]
  Preferences -.planned.-> Personalisation[Personalised ranking]
```

**Status:** only identity, role and tenant are collected. No body measurements, occasion preferences, colour preferences or style history are stored. The UI does not pretend to personalise beyond the current request parameters.

## User profile processing

```mermaid
sequenceDiagram
  participant U as User
  participant UI as Frontend
  participant B as Backend
  participant DB as Database
  U->>UI: Login
  UI->>B: POST /api/auth/login
  B->>DB: Find tenant + user
  B->>B: Verify BCrypt + issue JWT
  B-->>UI: token + user profile
  UI->>B: GET /api/auth/me
  B-->>UI: Current session
```

The stored profile is deliberately minimal: email, full name, role, active flag and tenant. Password hashes are never serialised.

## Personalisation workflow

```mermaid
flowchart LR
  Request[Designer request context] --> Rules[Deterministic recommendation rules]
  Rules --> Result[Explainable result]
  Result --> UI
  History[Interaction history] -.not stored.-> Future[Future feedback loop]
  classDef future fill:#1b1020,stroke:#9b6cff,color:#ede0ff,stroke-dasharray:5 5;
  class History,Future future;
```

Personalisation is limited to the explicit context in each request. Cross-session learning is **planned**, not implemented.

## Fashion search and filtering

| Search surface | Implemented | Notes |
|---|---|---|
| Garments by collection | Yes | `GET /api/garments?collectionId=` |
| Audit ledger text filter | Yes | Client-side over the loaded page |
| Production eligible garments | Yes | Client-side filtering |
| Fabric / inventory status summaries | Yes | Computed in the frontend |
| Full-text catalogue search | No | Planned |
| Visual search over real images | No | Similarity uses palette profiles |
| Marketplace search | No | Not in scope |

## Product discovery workflow

```mermaid
flowchart LR
  Visitor[Visitor] --> Public[Public showroom by slug]
  Public --> Published{Published?}
  Published -- no --> Hidden[Not available]
  Published -- yes --> Looks[Collection + garment looks]
  Looks --> Scene[3D runway]
```

Public discovery is intentionally limited to published showrooms. It does not expose tenant lists, costs or private design records.

## Fashion analytics workflow

```mermaid
flowchart TB
  Garments --> Dashboard
  Orders --> Dashboard
  Stages --> Dashboard
  Trends --> Dashboard
  Sustainability --> Dashboard
  Dashboard --> Metrics[Counts, status mix, production load, circularity]
  Metrics --> Team[Studio team]
```

Dashboard analytics are computed from tenant-scoped records. They describe the studio's own data, not market intelligence.

## Intelligence taxonomy

| Capability | Status |
|---|---|
| Image category classification | Implemented, development model |
| Silhouette prediction | Implemented, development model |
| Dominant colour extraction | Implemented |
| Similarity search | Implemented, palette catalogue |
| Trend analysis | Implemented, synthetic index |
| Palette generation | Implemented |
| Demand forecasting | Implemented, simple OLS |
| Material recommendation | Implemented, transparent scoring |
| Outfit generation | Not implemented |
| Trend scraping | Not implemented |
| Personal style profile | Not implemented |
