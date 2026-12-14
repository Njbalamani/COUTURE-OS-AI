# API Documentation

Base URL in development: `http://127.0.0.1:8080`. All `/api/**` routes except the public showroom require `Authorization: Bearer <jwt>`.

Health: `GET /actuator/health`  
OpenAPI UI: `GET /swagger-ui.html`  
OpenAPI JSON: `GET /v3/api-docs`

## Authentication

### `POST /api/auth/login`

```json
{
  "tenantSlug": "maison-aurelia",
  "email": "admin@coutureos.ai",
  "password": "Couture#2026"
}
```

Returns a bearer `token` and current `user` session. Demo password is development-only.

### `GET /api/auth/me`

Returns the current session from the bearer token. `401` when unauthenticated.

### `GET /api/auth/users`

Requires `BRAND_MANAGER` or `ANALYST`.

### `POST /api/auth/users`

Requires `BRAND_MANAGER`. Payload: `email`, `fullName`, `role`, `password` (10–100 chars).

## Analytics

| Method | Path | Purpose |
|---|---|---|
| GET | `/api/analytics/dashboard` | Counts, collection progress, production and trend summary |
| GET | `/api/analytics/collections/{id}` | Collection-level analytics |

## Brands and designers

| Method | Path | Purpose |
|---|---|---|
| GET | `/api/brands` | List tenant brands |
| GET | `/api/brands/{id}` | Brand detail |
| POST | `/api/brands` | Create brand |
| PUT | `/api/brands/{id}` | Update brand |
| GET | `/api/designers` | List designers |
| POST | `/api/designers` | Create designer |
| PUT | `/api/designers/{id}` | Update designer |

## Collections and samples

| Method | Path | Purpose |
|---|---|---|
| GET | `/api/collections` | List collections |
| GET | `/api/collections/{id}` | Collection detail |
| POST | `/api/collections` | Create collection |
| PUT | `/api/collections/{id}` | Update collection |
| PATCH | `/api/collections/{id}/lifecycle` | Advance lifecycle |
| GET | `/api/samples` | List samples |
| POST | `/api/samples` | Request sample |
| PATCH | `/api/samples/{id}/status` | Update sample status |

## Garments

| Method | Path | Purpose |
|---|---|---|
| GET | `/api/garments` | List garments; supports filters where implemented |
| GET | `/api/garments/{id}` | Detail |
| POST | `/api/garments` | Create garment |
| PUT | `/api/garments/{id}` | Update garment |
| PATCH | `/api/garments/{id}/status` | Update status; AI concept approval requires reviewer note |
| GET | `/api/garments/{id}/components` | Bill of materials |
| POST | `/api/garments/{id}/components` | Add component |
| DELETE | `/api/components/{id}` | Remove component |
| GET | `/api/garments/{id}/revisions` | Revision history |
| POST | `/api/garments/{id}/revisions` | Add revision |
| GET | `/api/garments/{id}/lifecycle` | Lifecycle state |

Example validation error when approving an AI concept without a note:

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "A reviewer note is required before approving an AI-generated concept"
}
```

## Materials and inventory

| Method | Path | Purpose |
|---|---|---|
| GET/POST | `/api/suppliers` | List/create suppliers |
| PUT | `/api/suppliers/{id}` | Update supplier |
| GET/POST | `/api/fabrics` | List/create fabrics |
| PUT | `/api/fabrics/{id}` | Update fabric |
| GET/POST | `/api/batches` | List/create material batches |
| PATCH | `/api/batches/{id}/status` | Update batch status |
| GET/POST | `/api/inventory` | List/create inventory items |
| PUT | `/api/inventory/{id}` | Update inventory |

## Production and quality

| Method | Path | Purpose |
|---|---|---|
| GET | `/api/production/orders` | List orders |
| GET | `/api/production/orders/{id}` | Order detail |
| POST | `/api/production/orders` | Create order |
| PUT | `/api/production/orders/{id}` | Update order |
| PATCH | `/api/production/orders/{id}/status` | Update order status |
| POST | `/api/production/orders/{id}/stages` | Add stage |
| PATCH | `/api/production/stages/{id}/status` | Update stage status |
| GET | `/api/production/inspections` | List inspections |
| POST | `/api/production/inspections` | Record inspection |
| GET | `/api/production/analytics` | Production summary |

## Intelligence

These endpoints proxy to the AI engine and return development-data metadata.

| Method | Path | AI path |
|---|---|---|
| POST | `/api/intelligence/design-recommend` | `/v1/design/recommend` |
| POST | `/api/intelligence/palette` | `/v1/color/palette` |
| POST | `/api/intelligence/classify` | `/v1/classify/image` |
| POST | `/api/intelligence/similarity` | `/v1/similarity/search` |
| POST | `/api/intelligence/forecast` | `/v1/forecast/demand` |
| POST | `/api/intelligence/material-recommend` | `/v1/materials/recommend` |
| POST | `/api/intelligence/trend-analysis` | `/v1/trends/analyze` |
| GET | `/api/intelligence/models` | `/v1/models` |

Access: authenticated studio users. Classification/similarity payloads use `imageBase64`; never send private images without consent.

## Trends

| Method | Path | Purpose |
|---|---|---|
| GET | `/api/trends` | List trends |
| POST | `/api/trends` | Create trend |
| PUT | `/api/trends/{id}` | Update trend |

## Showrooms

| Method | Path | Auth | Purpose |
|---|---|---|---|
| GET | `/api/showrooms` | Bearer | List showrooms |
| GET | `/api/showrooms/{id}` | Bearer | Detail |
| POST | `/api/showrooms` | Bearer | Create |
| PUT | `/api/showrooms/{id}` | Bearer | Update |
| PATCH | `/api/showrooms/{id}/publish` | Bearer | Publish/unpublish |
| GET | `/api/public/showrooms/{slug}` | Public | Published showroom payload |

## Assets

| Method | Path | Purpose |
|---|---|---|
| GET | `/api/assets` | List assets |
| GET | `/api/assets/{id}` | Asset metadata |
| POST | `/api/assets/upload` | Multipart upload |
| GET | `/api/assets/{id}/download` | Download stored bytes |
| DELETE | `/api/assets/{id}` | Delete asset |

Limits: 25 MB request, 15 MB image, 25 MB model by application properties. Validate content type and ownership.

## Sustainability

| Method | Path | Purpose |
|---|---|---|
| GET | `/api/sustainability/records` | List records; optional `garmentId` |
| POST | `/api/sustainability/records` | Create record |
| PATCH | `/api/sustainability/records/{id}/status` | Verify/log status |
| GET | `/api/sustainability/analytics` | Totals and circularity |

## Audit

| Method | Path | Purpose |
|---|---|---|
| GET | `/api/audit` | Recent tenant audit events |

## AI engine routes

Base URL: `http://127.0.0.1:8000`.

| Method | Path | Purpose |
|---|---|---|
| GET | `/health` | Liveness and model version |
| GET | `/v1/models` | Registry metadata |
| POST | `/v1/classify/image` | Category, silhouette, colours, explanation |
| POST | `/v1/similarity/search` | Cosine-ranked development catalogue |
| POST | `/v1/trends/analyze` | Trend signals |
| POST | `/v1/design/recommend` | Design concept |
| POST | `/v1/color/palette` | Seasonal palette |
| POST | `/v1/forecast/demand` | Demand forecast |
| POST | `/v1/materials/recommend` | Material ranking |

## Error model

| Status | Meaning |
|---|---|
| 400 | Validation, malformed base64/image, invalid transition |
| 401 | Missing/expired token or bad credentials |
| 403 | Role or tenant access denied |
| 404 | Resource not found in this tenant |
| 409 | Conflict where implemented |
| 500 | Unexpected server error |
| 503 | AI/dependency unavailable |

Do not expose stack traces or secrets in production responses.
