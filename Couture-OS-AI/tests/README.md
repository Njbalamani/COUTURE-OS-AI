# Test Index

The canonical automated suites live beside the code they test. This folder documents and orchestrates cross-cutting validation.

| Area | Canonical suite | Command |
|---|---|---|
| Frontend | `frontend/src/**/*.test.ts(x)` | `cd frontend && npm.cmd test -- --run` |
| Backend | `backend/src/test/java` | `cd backend && .\mvnw.cmd test` |
| AI engine | `ai-engine/tests` | `cd ai-engine && python -m pytest -q` |
| Integration | `tests/integration` + `scripts/smoke-test.ps1` | Start services, then run the smoke script |
| Recommendations | `ai-engine/tests` | same pytest command |
| Security | `scripts/check-no-secrets.ps1` + review checklist | see `tests/security/README.md` |

Run all suites with:

```powershell
.\scripts\test-all.ps1
```
