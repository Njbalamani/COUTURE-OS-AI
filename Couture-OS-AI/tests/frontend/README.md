# Frontend Tests

Vitest covers formatting and API-client helpers in `frontend/src`. Run:

```powershell
cd frontend
npm.cmd test -- --run
```

Production compile check:

```powershell
npm.cmd run build
```

Browser routes are smoke-tested against the Vite server at `/login`, `/showcase/aurora-runway`, `/intelligence`, `/showroom` and the protected dashboard. Screenshots are captured in `assets/screenshots/`.
