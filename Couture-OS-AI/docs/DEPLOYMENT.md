# Deployment

## Runtime prerequisites

| Component | Requirement |
|---|---|
| Java | JDK 21 |
| Node | Node 20+ and npm |
| Python | 3.12 recommended |
| Database | PostgreSQL 16 for production-style runs; H2 for local demo |
| Containers | Docker Engine + Compose v2, optional |
| Kubernetes | kubectl and a cluster, optional |

## Local development — three terminals

### 1. AI engine

```powershell
cd Couture-OS-AI\ai-engine
python -m venv .venv
.\.venv\Scripts\Activate.ps1
python -m pip install -r requirements.txt
python -m uvicorn app.main:app --host 127.0.0.1 --port 8000
```

Expected: `Uvicorn running on http://127.0.0.1:8000`; `GET /health` returns `{"status":"ok",...}`.

### 2. Backend with H2

```powershell
cd Couture-OS-AI\backend
.\mvnw.cmd -q -DskipTests package
java -jar target\couture-os-api-1.0.0.jar --spring.profiles.active=h2 --server.port=8080 --app.uploads.dir=.\uploads
```

Expected: Spring Boot starts on `:8080`; `/actuator/health` reports `UP`; demo data is seeded.

### 3. Frontend

```powershell
cd Couture-OS-AI\frontend
npm.cmd install
npm.cmd run dev -- --host 127.0.0.1 --port 5173
```

Open `http://127.0.0.1:5173/login`.

## Local development — PostgreSQL

```powershell
cd Couture-OS-AI
docker compose up -d postgres
```

Then run the backend without the `h2` profile:

```powershell
cd backend
$env:DB_URL="jdbc:postgresql://localhost:5432/coutureos"
$env:DB_USER="couture"
$env:DB_PASSWORD="<your-password>"
java -jar target\couture-os-api-1.0.0.jar
```

Flyway applies `V1__initial_schema.sql`; Hibernate validates the schema.

## Complete container stack

```bash
cd Couture-OS-AI
docker compose build
docker compose up -d
docker compose logs -f
```

| Service | Host URL |
|---|---|
| Frontend | `http://localhost:8088` |
| Backend | `http://localhost:8080` |
| AI engine | internal `http://ai-engine:8000` |
| PostgreSQL | `localhost:5432` |
| Redis | internal `redis:6379` |

Stop:

```bash
docker compose down
```

Remove volumes only when you intentionally want to delete data:

```bash
docker compose down -v
```

**Verification note:** Docker runtime verification was blocked in this environment because the Docker engine/service was unavailable. Configuration and YAML were validated, but do not claim container runtime success until `docker compose up` succeeds on a host with Docker running.

## Kubernetes

Manifests: `infra/k8s/couture-os.yaml`.

```bash
kubectl apply -f infra/k8s/couture-os.yaml
kubectl -n couture-os get pods,svc,ingress
```

The manifest uses placeholder registry images (`ghcr.io/example/...`). Replace them with images you build and push:

```bash
docker build -t ghcr.io/<owner>/couture-os-api:1.0.0 ./backend
docker build -t ghcr.io/<owner>/couture-os-ai:1.0.0 ./ai-engine
docker build -t ghcr.io/<owner>/couture-os-web:1.0.0 ./frontend
docker push ghcr.io/<owner>/couture-os-api:1.0.0
docker push ghcr.io/<owner>/couture-os-ai:1.0.0
docker push ghcr.io/<owner>/couture-os-web:1.0.0
```

Update the manifest image names, secret values and ingress host before applying. The AI service should not be exposed publicly.

## Environment variables

| Variable | Required in production | Purpose |
|---|---|---|
| `DB_URL` | Yes | JDBC PostgreSQL URL |
| `DB_USER` | Yes | Database user |
| `DB_PASSWORD` | Yes | Database password |
| `JWT_SECRET` | Yes | 64+ character signing secret |
| `CORS_ORIGINS` | Yes | Allowed frontend origins |
| `AI_SERVICE_URL` | Yes | Internal AI base URL |
| `UPLOAD_DIR` | Yes | Persistent upload path |
| `SEED_ENABLED` | Yes | Must be `false` in production |
| `REDIS_HOST` / `REDIS_PORT` | Optional | Reserved for future caching |

## Health checks

- Backend: `GET /actuator/health`
- AI: `GET /health`
- Frontend: HTTP 200 on `/`
- PostgreSQL: `pg_isready`
- Redis: `redis-cli ping`

## Scaling notes

- The backend is stateless apart from uploads; scale horizontally with shared object storage.
- AI model training at startup is expensive; production should pre-train and load artefacts.
- Use a managed PostgreSQL service and connection pooling.
- Put AI behind a private service and gateway.
- Add CDN caching for the static frontend.

## Rollback

1. Deploy the previous immutable image tag.
2. Keep Flyway migrations backward-compatible; do not drop columns in the same release.
3. Restore database from backup only for a confirmed data incident.
4. Verify health and run `scripts/smoke-test.ps1` after rollback.

## Production checklist

- [ ] TLS everywhere.
- [ ] Unique secrets in a secret manager.
- [ ] Seed disabled.
- [ ] Restricted CORS.
- [ ] Private AI service.
- [ ] Database backups and migration plan.
- [ ] Upload malware scanning and object storage.
- [ ] Logging, metrics, alerts and audit retention.
- [ ] Dependency/image scanning.
- [ ] Privacy notice and incident response.
