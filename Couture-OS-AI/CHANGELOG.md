# Changelog

All notable changes to COUTURE OS AI are documented here. The project follows semantic versioning once it leaves the development stage.

## [1.0.0] - 2026-12-14

### Added

- Tenant-aware couture operating system with Spring Boot 3.4 / Java 21 backend.
- React 19, TypeScript, Vite and React Three Fiber frontend with eleven pages.
- FastAPI fashion intelligence service with image classification, colour extraction, silhouette prediction, similarity search, trend analysis, palette generation, demand forecasting and material recommendation.
- Twenty-three JPA domain entities covering brands, collections, garments, fabrics, suppliers, inventory, production, quality, sustainability, assets, showrooms and users.
- H2 development profile and PostgreSQL/Flyway production profile.
- JWT authentication, role model, tenant isolation and audit logging.
- AI concept review guardrail requiring a reviewer note before approval.
- Docker Compose stack, Kubernetes manifests and nginx production proxy.
- Frontend Vitest tests, backend MockMvc integration tests and AI pytest suite.
- Premium documentation, original SVG artwork, Mermaid architecture diagrams and repository governance files.
- Dedicated `Couture-OS-AI/` project folder inside the GitHub repository root.

### Known limitations

- Docker/Kubernetes runtime verification depends on a running Docker engine.
- AI models are trained on synthetic development data and are not production fashion classifiers.
- Outfit generation, collaborative personalisation, shopping cart, checkout and marketplace integrations are not implemented.
