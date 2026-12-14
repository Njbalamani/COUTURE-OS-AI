# Troubleshooting

## Frontend

### `npm.ps1 cannot be loaded because running scripts is disabled`

Use the Windows command shim instead:

```powershell
npm.cmd install
npm.cmd run dev
```

### Blank page or API 404

Check that the backend is on `:8080` and Vite proxy is active. Open DevTools Network; `/api/...` should proxy to `127.0.0.1:8080`.

### Build warns about a large chunk

The three.js bundle is intentionally large. The warning is not a build failure. Code-splitting the showroom route is a future optimisation.

### Login redirects back to login

- Confirm tenant `maison-aurelia` and password `Couture#2026`.
- Check backend `/api/auth/me` with the token.
- Clear `localStorage` if a stale session exists.
- Verify CORS includes the frontend origin.

### 3D canvas is empty

- Check WebGL support in the browser.
- Confirm the page console for asset/GLB errors.
- A missing GLB falls back to procedural garments; if the whole canvas fails, inspect the error boundary/console.

## Backend

### `Port 8080 was already in use`

```powershell
Get-NetTCPConnection -LocalPort 8080 | Select-Object OwningProcess
Stop-Process -Id <pid>
```

Or run with `--server.port=8081` and update the frontend proxy.

### Maven wrapper cannot download Maven

The first run needs network access to the configured distribution URL. If the network is blocked, install Maven locally and run `mvn` instead, or point the wrapper properties to an internal mirror.

### `Unknown lifecycle phase ".9.9"` when passing `-Dmaven=3.9.9`

PowerShell splits unquoted arguments containing dots. Quote the argument:

```powershell
.\mvnw.cmd wrapper:wrapper "-Dmaven=3.9.9"
```

### Flyway migration fails

- Check PostgreSQL is reachable and credentials are correct.
- Do not edit an applied migration; add a new version.
- Foreign-key order matters: referenced tables must be created before dependants.
- On H2 the Flyway profile is disabled by design.

### Hibernate validation error for `year`

`year` is a reserved word in H2/PostgreSQL. The entity maps the field to `release_year`; keep that mapping and the migration column aligned.

### `Double precision/scale` error

Do not put `precision`/`scale` on a `Double` rating field. Only fixed-decimal currency values use `BigDecimal`.

### AI intelligence endpoints return 503

Confirm AI is running on the configured `AI_SERVICE_URL` and `/health` returns ok. Check backend timeout (`AI_TIMEOUT_SECONDS`, default 12).

## AI engine

### `ModuleNotFoundError: app`

Run uvicorn from the `ai-engine` directory, or set `PYTHONPATH` to that directory.

### PyTorch unavailable or slow startup

The registry can fall back to scikit-learn. Install PyTorch from the appropriate index for your platform; startup training is intentionally small but still CPU work.

### Image rejected as invalid

- Payload must be valid base64 or a data URI.
- Supported image must decode through Pillow.
- Maximum 12 MB and minimum 16×16.
- Empty payload is rejected.

### Trend output says development data

That is correct. The service does not scrape live markets and labels synthetic trends explicitly.

## Database

### PostgreSQL connection refused

Start the database and verify port 5432:

```powershell
docker compose up -d postgres
docker compose ps
```

### Seed data is missing

- `SEED_ENABLED` must be true.
- Seeder is idempotent on tenant slug `maison-aurelia`; if the tenant exists, it skips.
- Use a fresh H2 run or a new PostgreSQL volume for a clean demo.

### Reset local database

```powershell
docker compose down -v
docker compose up -d postgres
```

This deletes local database data. Never run it against production.

## Docker / Kubernetes

### Docker engine unavailable

`docker` commands fail if Docker Desktop/Engine is not running. Start Docker and retry. Manifest YAML validation does not prove runtime success.

### Compose service cannot reach AI

Use the Compose service name `ai-engine`, not `localhost`, from the backend container. The environment is already set to `http://ai-engine:8000`.

### Kubernetes pods crash-loop

```bash
kubectl -n couture-os describe pod <pod>
kubectl -n couture-os logs <pod>
```

Check secret values, image names (`ghcr.io/example/...` placeholders must be replaced), PVC binding and database readiness.

## Security

### Suspected secret committed

1. Rotate the secret immediately.
2. Remove it from the working tree and history using a reviewed history-rewrite procedure.
3. Re-run `scripts/check-no-secrets.ps1`.
4. Record the incident and notify affected parties if data was exposed.

## Getting help

Include the command, OS, Java/Node/Python versions, service logs and the exact error. Never paste live tokens, passwords or private images.
