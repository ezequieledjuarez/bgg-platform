---
name: quarkus-service-scaffold
description: Create a new Quarkus microservice for the bgg portfolio with the standard Java 25 / Quarkus 4.0.1 pom, Podman Containerfiles, PostgreSQL + Flyway, health, metrics, OpenAPI, CI and tests. Use when adding a service such as auth, payments, catalog or any new bounded context.
---

# Quarkus Service Scaffold

Create a new service repository that matches the bgg portfolio. Read `references/conventions.md` before starting. Every domain in the new service must follow `Controller -> Service -> Repository` with `model`/`dto` separation (see ADR 0003).

## Ponytail discipline

- Load `ponytail`. A new service must be a real bounded context; if it is not,
  stop and recommend a module in an existing service.
- Reuse the wrapper, `scripts/podman-env.sh`, CI shape and conventions from
  `bgg`/`bgg-platform` instead of creating new tooling.
- Templates are a maximum, not a target. Delete unused files, dependencies,
  config, packages and methods before the first build. Do not add extensions or
  layers "for later".
- Keep the portfolio-required health, metrics, OpenAPI, Swagger UI, Flyway and
  Podman CI. Never cut validation, secret handling or tests for non-trivial
  behavior.
- Mark deliberate limits with `// ponytail: <limit>, <when to upgrade>` and end
  with what you skipped and the risk.

## Inputs

Confirm or infer:

- service id in kebab-case, for example `auth` or `payments`
- Java package, `org.ecommerce.<service>`
- HTTP port: products 8080, auth 8081, payments 8082, next services 8083+
- database name, `bgg_<service>`

## Workflow

1. Create the repository as a sibling of `bgg` and `bgg-platform`.
2. Copy the Maven wrapper and ignore file from `bgg`: `mvnw`, `mvnw.cmd`, `.mvn/` and `.gitignore`.
3. Copy the templates, preserving the paths in `references/conventions.md`:
   - `templates/pom.xml` -> `pom.xml`
   - `templates/application.properties` -> `src/main/resources/application.properties`
   - `templates/PingController.java` -> `src/main/java/{{PACKAGE}}/controller/PingController.java`
   - `templates/PingControllerTest.java` -> `src/test/java/{{PACKAGE}}/PingControllerTest.java`
   - `templates/Containerfile.jvm`, `templates/Containerfile.native-micro` -> `src/main/docker/`
   - `templates/.containerignore` -> `.containerignore`
   - `templates/ci.yml` -> `.github/workflows/ci.yml`
   - `templates/README.md` -> `README.md`
4. Replace `{{SERVICE}}`, `{{PACKAGE}}` and `{{PORT}}` everywhere.
5. Register the database name (`bgg_<service>`) in the portfolio docs and production provisioning; templates get it from `DB_URL`.
6. Copy `scripts/podman-env.sh` from `bgg-platform`.
7. Run `./mvnw -DskipTests package`.
8. Run `source scripts/podman-env.sh && ./mvnw test` (starts PostgreSQL through Podman Dev Services). Flyway logs `No migrations found` until the first real migration; that is expected.
9. In dev mode verify `GET /q/health`, `GET /q/openapi`, `GET /q/metrics` and `/api/ping`.
10. Add `opencode.json` pointing at the shared skills and the per-service Engram project:

```jsonc
{
  "$schema": "https://opencode.ai/config.json",
  "skills": { "paths": ["../bgg-platform/.opencode/skills"] },
  "mcp": {
    "servers": {
      "engram": {
        "type": "local",
        "command": [
          "/mnt/c/Users/ezequ/AppData/Local/engram/bin/engram.exe",
          "mcp",
          "--tools=agent"
        ],
        "environment": { "ENGRAM_PROJECT": "{{SERVICE}}" }
      }
    }
  }
}
```

The Engram executable path is machine-specific; adjust it or omit `mcp` when Engram is unavailable.

11. Install the shared agents into the new repository:

```bash
../bgg-platform/scripts/install-agents.sh .
```

Use `--copy` instead of relative symlinks when the repository cannot reference the sibling `bgg-platform` checkout.

## Guardrails

- Start from the templates, then delete every file, dependency, property,
  package and method the service does not use before the first build.
- The scaffold has no domain, so it starts with `controller/` only. Create
  `service/`, `repository/`, `model/`, `dto/`, `mapper/` and `exception/` when the
  first real domain arrives, following `Controller -> Service -> Repository`.
- Keep the dependency direction: a controller never imports a repository, model
  or Panache; services own transactions; models never leave service/repository.
- Keep only non-default configuration; do not restate Quarkus defaults.
- Podman only: never add Docker commands or wording.
- Never share a database between services.
- Flyway owns the schema; Hibernate schema management stays `none`.
- Use `PanacheEntityBase` with explicit `GenerationType.IDENTITY` for models in `model/` (see `quarkus-persistence-migration`).
- Keep production credentials in environment variables only.
- If the target repository already exists, adapt it instead of overwriting files.
