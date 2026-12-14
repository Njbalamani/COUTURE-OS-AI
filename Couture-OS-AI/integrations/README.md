# Integrations

COUTURE OS AI is intentionally self-contained. The current integrations are internal service boundaries, not third-party marketplace connectors.

| Integration | Direction | Protocol | Status |
|---|---|---|---|
| Frontend → backend | Browser to Spring Boot | HTTPS/JSON, JWT bearer | Implemented |
| Backend → AI engine | Spring Boot to FastAPI | HTTP/JSON | Implemented |
| Frontend → assets | Browser to Spring Boot | Multipart upload / download | Implemented |
| Backend → PostgreSQL | JDBC | SQL | Implemented |
| Backend → Redis | Spring Data Redis config | Redis protocol | Configured, non-critical |
| External fashion marketplace | — | — | Planned |
| Payment provider | — | — | Not implemented |
| Live trend provider | — | — | Planned; current trend index is synthetic |

## Configuration

| Variable | Purpose | Development default |
|---|---|---|
| `AI_SERVICE_URL` | AI engine base URL | `http://localhost:8000` |
| `AI_TIMEOUT_SECONDS` | AI request timeout | `12` |
| `CORS_ORIGINS` | Allowed browser origins | `http://localhost:5173,http://localhost:4173` |
| `UPLOAD_DIR` | Stored asset directory | `./uploads` |

Do not add API keys to source control. Put real integration credentials in the deployment secret store.
