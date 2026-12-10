# Cross-service contracts

OpenAPI 3.1 contracts are the source of truth for cross-service HTTP APIs.

- One file per service: `<context>.yaml` (`products.yaml`, `auth.yaml`, `payments.yaml`).
- Generate and update them with the `contract-generator` agent, or by hand when the change is small.
- `api-documenter` owns the human-readable docs in `docs/api/` and must not edit these contracts. If docs and a contract disagree, update the contract first.
- Validate before committing:

```bash
python3 -c 'import yaml,sys; yaml.safe_load(open(sys.argv[1]))' contracts/<service>.yaml
npx --yes @redocly/cli lint contracts/<service>.yaml
```

- Breaking changes require a new API version and an ADR in `docs/adr/`.
- Never expose JPA entities, internal columns or secrets in a contract.
- Use `application/problem+json` with the shared `ProblemDetail` schema for errors.
