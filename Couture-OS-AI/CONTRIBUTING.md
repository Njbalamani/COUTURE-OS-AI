# Contributing to COUTURE OS AI

Thank you for treating this project like an atelier: with precision, restraint and respect for the craft.

## Code of conduct

Be professional, inclusive and constructive. Critique the work, never the person. Do not submit copyrighted runway imagery, unlicensed character art or private user data.

## Development workflow

1. Fork the repository or create a short-lived branch from `main`.
2. Keep the `Couture-OS-AI/` project folder intact; do not move applications back to the repository root.
3. Make a focused change and add or update tests.
4. Run the relevant validation commands from `docs/TESTING.md`.
5. Open a pull request that explains the design decision, risk and verification evidence.

## Commit style

Use conventional, imperative commits:

```text
feat: add fabric traceability filter
fix: reject unsupported upload content types
docs: clarify AI development-data guardrail
test: cover AI concept approval note
```

## Engineering standards

- Java: constructor injection, service-layer transactions, no secrets in source.
- TypeScript: typed API models, accessible controls, no `any` unless justified.
- Python: validate every input, keep model metadata explicit, label development data.
- SQL: additive Flyway migrations; never rewrite an applied migration.
- Documentation: describe only implemented behaviour, or label it clearly as planned.

## Security

Never commit `.env` files, access tokens, private keys, real customer images or production credentials. Report vulnerabilities as described in `SECURITY.md`.

## Visual assets

All artwork must be original or properly licensed. Use the obsidian, champagne-gold, ivory, burgundy, navy, rose and violet palette. Do not imitate a living designer's trademarked collection or use copyrighted anime characters.

## License

By contributing, you agree that your contribution is licensed under the MIT License in `LICENSE`.
