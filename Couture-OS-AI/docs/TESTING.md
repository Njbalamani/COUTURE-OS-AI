# Testing

## Actual execution results — 2026-12-14

All commands were executed from `Couture-OS-AI/` unless a working directory is stated.

| Suite / check | Command | Result |
|---|---|---|
| Frontend unit tests | `cd frontend; npm.cmd test -- --run` | 1 file, 4 tests passed; 11.47 s |
| Frontend production build | `cd frontend; npm.cmd run build` | Passed; 661 modules; CSS 18.60 kB; JS 1,243.70 kB; chunk-size warning only |
| Backend integration tests | `cd backend; .\mvnw.cmd -q test` | 3 tests, 0 failures, 0 errors, 0 skipped; 22.94 s |
| AI tests | `cd ai-engine; python -m pytest -q` | 7 passed, 4 warnings in 17.89 s |
| Live service smoke | `powershell -ExecutionPolicy Bypass -File scripts/smoke-test.ps1` | AI ok; login/dashboard ok; showroom `Aurora Runway`; 6 garments |
| Frontend HTTP | `GET http://127.0.0.1:5173/` | 200, 1005 bytes |
| Secret scan | `scripts/check-no-secrets.ps1` | No high-confidence secret patterns found |
| YAML validation | Python `yaml.safe_load` / `safe_load_all` | Compose and K8s manifests parse |

## Test structure

| Area | Location | Framework |
|---|---|---|
| Frontend | `frontend/src/lib/format.test.ts` | Vitest 2 |
| Backend | `backend/src/test/java/com/coutureos/CoutureApiIntegrationTest.java` | JUnit 5 + MockMvc |
| AI | `ai-engine/tests/test_api.py` | pytest + FastAPI TestClient |
| Cross-service | `scripts/smoke-test.ps1` | PowerShell HTTP checks |
| Security | `scripts/check-no-secrets.ps1` | Pattern scan |

## What is covered

### Frontend

- Date, number and currency formatting helpers.
- TypeScript compilation through `tsc -b`.
- Vite production bundling.

### Backend

- Unauthenticated protected endpoint returns `401`.
- Dashboard data is tenant-scoped.
- Approving an AI concept without a reviewer note is rejected.
- Production order creation and stage progression follow the state graph.

### AI engine

- `/health` and `/v1/models` metadata.
- Category classification and confidence bounds.
- Invalid image rejection.
- Similarity ranking order.
- Trend and palette contracts.
- Demand forecast bounds.
- Material and design recommendation structures.

### Integration

- AI `/health` returns `ok`.
- Demo login succeeds.
- Authenticated dashboard aggregate returns `summary.garments = 6`.
- Public showroom returns `Aurora Runway`.

### Visual validation

Headless Edge captured actual application screens:

- `assets/screenshots/login.png`
- `assets/screenshots/public-showroom.png`

## Warnings and known issues

| Item | Interpretation |
|---|---|
| Vite chunk > 500 kB | three.js bundle; build still succeeds |
| scikit-learn `multi_class` / `iprint` warnings | Library deprecations; tests pass |
| Spring Data Redis store-identification logs | Redis is configured but not used; harmless |
| Byte Buddy dynamic agent warning | Runtime instrumentation notice, not a test failure |
| Docker not runtime-tested | Docker engine unavailable; manifests only parse-validated |

## Not claimed

- No browser console error-free assertion was automated.
- No load, accessibility audit, penetration test or visual regression suite was run.
- No Docker Compose/Kubernetes runtime test succeeded in this environment.
- No production model-accuracy validation was performed.

## Re-run everything

```powershell
cd Couture-OS-AI
powershell -ExecutionPolicy Bypass -File .\scripts\test-all.ps1
```

The script runs frontend tests, backend tests and AI tests in sequence. Start services before running the separate smoke test.
