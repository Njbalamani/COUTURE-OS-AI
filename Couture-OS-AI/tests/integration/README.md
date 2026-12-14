# Integration Tests

`scripts/smoke-test.ps1` verifies the three live services without creating production data:

1. AI `/health` returns `status: ok`.
2. Backend login succeeds for the seeded demo tenant.
3. Authenticated dashboard analytics load.
4. The published Aurora Runway showroom loads publicly.

```powershell
.\scripts\smoke-test.ps1
```

Prerequisites: AI on `:8000`, backend on `:8080`, seed enabled. This is a development smoke check, not a load or penetration test.
