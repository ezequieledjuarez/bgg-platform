# bgg-platform

Shared conventions, skills and local infrastructure for the bgg portfolio: separate Quarkus microservices, one bounded context per service, Podman-only.

## Services

| Repo            | Context  | HTTP  | Database        |
| --------------- | -------- | ----- | --------------- |
| `bgg`           | products | 8080  | `bgg_products`  |
| `bgg-auth`      | auth     | 8081  | `bgg_auth`      |
| `bgg-payments`  | payments | 8082  | `bgg_payments`  |

Every service is a separate Git repository cloned next to this one. Never share a database or JPA models between services.

## Stack

- Java 25 / Quarkus 4.0.1 (Maven wrapper)
- PostgreSQL per service, Flyway migrations
- REST between services now, Kafka/RabbitMQ later
- Keycloak/OIDC for authentication; services are OAuth2 resource servers
- SmallRye Health (`/q/health`), Micrometer/Prometheus (`/q/metrics`), OpenAPI (`/q/openapi`)

## Service architecture

Every domain stays inside its service and follows `Controller -> Service -> Repository`:

- `controller/`: `*Controller`, HTTP and OpenAPI only; never touches repositories, models or Panache.
- `service/`: `*Service` interface plus `*ServiceImpl`; owns use cases and transactions.
- `repository/`: `*Repository` interface plus `*RepositoryImpl`; owns persistence and Panache.
- `model/`: JPA entities mapped to the database.
- `dto/`: API request and response records.
- `mapper/`: the only place that converts `model <-> dto`.

## Podman-only workflow

Create your local environment file from the committed template, then start the
local infrastructure:

```bash
cp .env.example .env   # dev-only credentials; .env is ignored by Git
systemctl --user enable podman.socket --now
source scripts/podman-env.sh
podman info
podman compose up -d
```

`compose.yaml` reads every credential from `.env`; it holds no secrets. The
stack provides Keycloak with its own PostgreSQL, plus a shared dev PostgreSQL
that hosts one database per service (`bgg_products`, `bgg_auth`,
`bgg_payments`). Databases and roles are created on first start by
`postgres/init/`; the script only runs against an empty data volume.

From a service repository, source the shared script or copy it locally:

```bash
source ../bgg-platform/scripts/podman-env.sh
./mvnw test
```

In `dev`, a service connects to the compose PostgreSQL from `.env`; export the
variables before starting it:

```bash
set -a && source ../bgg-platform/.env && set +a
./mvnw quarkus:dev
```

`test` keeps using Quarkus Dev Services, which start an isolated PostgreSQL
through the Podman socket. No Docker daemon is used.

## Skills

Project skills live in `.opencode/skills/` and are referenced from each service's `opencode.json`:

```jsonc
{
  "$schema": "https://opencode.ai/config.json",
  "skills": { "paths": ["../bgg-platform/.opencode/skills"] }
}
```

- `ponytail` — smallest complete change; applies to every skill, agent and code path.
- `quarkus-service-scaffold` — create a new service consistently.
- `quarkus-api-endpoint` — add a REST endpoint, DTOs, errors and tests.
- `quarkus-persistence-migration` — add a Panache model, repository and Flyway migration.
- `quarkus-testing-podman` — run and troubleshoot tests with Podman.

All skills and agents follow the `ponytail` ruleset. Add a `Ponytail discipline` section to any new skill.

## Agents

Shared subagents live in `.opencode/agent/` and are installed into each service repository:

- `code-implementer` — implement features, fixes, endpoints and migrations.
- `unit-test-writer` — write and run fast `*Test` coverage.
- `integration-test-writer` — write and run `*IT` tests against the packaged app.
- `security-reviewer` — read-only security review of code, dependencies and config.
- `contract-generator` — maintain OpenAPI contracts under `contracts/`.
- `api-documenter` — maintain human-readable API docs under `docs/api/` from the contract.
- `decision-documenter` — record decisions as ADRs under `docs/adr/` and update the index.
- `git-committer` — review pending changes for secrets or PII, then commit them with Conventional Commits 1.0.0.

Typical flow: `code-implementer` → `unit-test-writer` → `integration-test-writer` → `contract-generator` → `api-documenter` → `security-reviewer` → `decision-documenter` → `git-committer`.

Engram MCP is enabled per repository in `opencode.json` with `ENGRAM_PROJECT` (`bgg`, `bgg-platform`, future service ids). Files under `docs/` and `contracts/` remain the source of truth; the Engram executable path is machine-specific.

Install them into a service repo:

```bash
cd ../bgg
../bgg-platform/scripts/install-agents.sh
```

The installer creates relative symlinks by default. Use `--copy` for a standalone repository that cannot reference the sibling `bgg-platform` checkout.

## Layout

```text
bgg-platform/
├── .opencode/agent/      # shared subagents
├── .opencode/skills/     # shared agent skills
├── contracts/            # OpenAPI contracts shared between services
├── docs/api/             # human-readable API documentation
├── docs/adr/             # architecture decision records
├── docs/stories/         # pre-spec product stories and epics
├── keycloak/             # development-only Keycloak realm import
├── postgres/init/        # dev-only per-service database bootstrap
├── scripts/              # Podman helpers and agent installer
├── .env.example          # committed template; copy to .env
└── compose.yaml          # Keycloak + PostgreSQL for local infrastructure
```
