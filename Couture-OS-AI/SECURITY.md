# Security Policy

## Supported versions

| Version | Supported |
|---|---|
| 1.x | Yes, current development line |

## Reporting a vulnerability

Please report suspected vulnerabilities privately through the GitHub profile of the maintainer, **N J Bala Manikantan**: <https://github.com/Njbalamani>. Do not open a public issue containing an exploit, credential or private user image.

Include the affected endpoint or file, reproduction steps, impact and any suggested mitigation. You can expect an acknowledgement and a coordinated disclosure decision.

## Security model

- JWT bearer authentication; passwords are BCrypt-hashed and never serialised.
- Tenant-scoped JPA entities and `TenantContext` filtering prevent cross-tenant reads in normal request flows.
- Role enum: `BRAND_MANAGER`, `DESIGNER`, `MANUFACTURER`, `SUSTAINABILITY_OFFICER`, `ANALYST`, `VIEWER`.
- Uploads are limited by Spring multipart settings and application image/model size limits.
- Public showroom access is intentionally read-only and slug-based.
- Audit logs capture actor, action, entity and IP address for privileged changes.
- AI responses include `isDevelopmentData: true`; AI garments require a reviewer note before approval.

## Development credentials

The seeder creates demo accounts for tenant `maison-aurelia` with the shared development password `Couture#2026`. These credentials are intentionally public for local evaluation. **Never reuse them in production.** Set `SEED_ENABLED=false` outside a demo environment.

The committed JWT fallback is a development placeholder. Production deployments must set a unique `JWT_SECRET` of at least 64 random characters and rotate it if exposure is suspected.

## Known limitations

- AI service CORS currently allows all origins because it is intended as an internal service. Restrict it before exposing it publicly.
- Redis is configured but not used as a critical dependency; health exposure is disabled.
- There is no payment, checkout or customer PII workflow in this version.
- Dependency and container image scanning should be added to CI.
- Docker and Kubernetes manifests have not been runtime-verified in this environment.
