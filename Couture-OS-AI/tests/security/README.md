# Security Validation

Run the high-confidence secret scan before committing:

```powershell
.\scripts\check-no-secrets.ps1
```

Manual checklist:

- [ ] No `.env`, token, private key or customer image is staged.
- [ ] Demo password is documented as development-only.
- [ ] `JWT_SECRET` is replaced in production.
- [ ] `CORS_ORIGINS` is narrowed in production.
- [ ] Upload content type and size limits are enforced.
- [ ] AI service is not publicly exposed without authentication.
- [ ] `SEED_ENABLED=false` for production.
- [ ] Dependency and container scans run in CI.

Known limitations are listed in `docs/SECURITY_AND_PRIVACY.md` and `SECURITY.md`.
