# Security and Privacy

## Authentication

- `POST /api/auth/login` validates tenant slug, email and BCrypt password.
- The backend issues a signed JWT with expiry (default 720 minutes) and issuer `couture-os-ai`.
- The frontend stores the session locally and sends `Authorization: Bearer <token>`.
- `GET /api/auth/me` restores the current session.
- Disabled users cannot authenticate.

```mermaid
sequenceDiagram
  participant U as User
  participant UI as Browser
  participant API as Backend
  participant DB as Database
  U->>UI: Credentials
  UI->>API: POST /api/auth/login
  API->>DB: Lookup tenant + user
  API->>API: BCrypt verify
  API-->>UI: JWT + safe user profile
  UI->>API: Subsequent requests with Bearer token
  API->>API: Validate signature/expiry + set tenant context
```

## Authorisation

| Role | Typical rights |
|---|---|
| BRAND_MANAGER | Broad studio access; user creation; approvals; publishing |
| DESIGNER | Collections, garments, components, revisions, AI concepts |
| MANUFACTURER | Production orders, stages, inspections |
| SUSTAINABILITY_OFFICER | Sustainability records and verification |
| ANALYST | Read analytics and audit |
| VIEWER | Limited read access |

Method-level `@PreAuthorize` guards sensitive actions. The UI also hides unavailable actions, but the backend is the security boundary.

## Tenant isolation

- Tenant id is derived from the authenticated principal.
- Tenant-owned entities extend `TenantEntity`.
- Repositories use tenant-scoped finders such as `findByIdAndTenantId`.
- Cross-tenant ids should return not-found or forbidden; they must never be trusted from request payloads.
- Audit entries are tenant-scoped.

## Upload security

| Control | Value |
|---|---|
| Multipart request limit | 25 MB |
| Image limit | 15 MB |
| Model limit | 25 MB |
| AI decode limit | 12 MB |
| Minimum image dimension | 16 × 16 |

Recommendations:

- Validate MIME type by content, not only filename.
- Reject SVG and active content unless sanitised.
- Generate random storage keys; never trust client paths.
- Serve downloads with safe `Content-Disposition` and content type.
- Scan uploads before production use.
- Store private images outside the web root and require authorization.

## Secrets

- `.env.example` contains placeholders only.
- The development JWT fallback is public and must be replaced.
- Demo password `Couture#2026` is documented for local evaluation only.
- Never commit real API keys, tokens, private keys or customer images.
- Run `scripts/check-no-secrets.ps1` before release.

## CORS

- Backend default allows `http://localhost:5173` and `http://localhost:4173`.
- Compose default allows `http://localhost:8088`.
- AI service currently allows all origins for internal development. Restrict it before public exposure and place it behind the backend or service mesh.

## Data privacy

- Store only necessary profile data: email, name, role, tenant.
- Do not store body measurements or private images without explicit consent.
- Public showrooms must expose only published presentation data.
- Define retention and deletion for uploads, audit logs and AI-generated assets.
- Avoid logging passwords, tokens, private image content or personal data.
- For production, add a privacy notice, lawful basis, data subject request process and data processing agreements with vendors.

## Known risks and limitations

| Risk | Status |
|---|---|
| Public development credentials | Documented; must be disabled in production |
| Permissive AI CORS | Development-only; restrict |
| Local filesystem uploads | Suitable for demo; use object storage in production |
| No dependency scanning in CI | Planned |
| No rate limiting | Planned |
| No refresh-token rotation | JWT expiry only |
| No payment/PII workflows | Not implemented |
| Docker/K8s security not runtime-tested | Pending Docker engine |

## Production checklist

- [ ] Set unique `JWT_SECRET` in a secret manager.
- [ ] Set strong `DB_PASSWORD`.
- [ ] Set `SEED_ENABLED=false`.
- [ ] Narrow `CORS_ORIGINS`.
- [ ] Put AI behind private networking/authentication.
- [ ] Terminate TLS at ingress.
- [ ] Enable dependency and image scanning.
- [ ] Add rate limiting and audit retention.
- [ ] Review upload malware scanning and storage ACLs.
- [ ] Document privacy and incident response.
