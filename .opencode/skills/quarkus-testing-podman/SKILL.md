---
name: quarkus-testing-podman
description: Run and troubleshoot Quarkus unit and integration tests that need PostgreSQL using Podman only, with Dev Services/Testcontainers, a Podman socket, rootless Ryuk settings and GitHub Actions setup. Use when tests fail to find a container runtime, when adding database tests, or when configuring CI.
---

# Quarkus Testing With Podman

Use this skill whenever a Quarkus test needs a database or the build fails with `Previous attempts to find a Docker environment failed`. The project uses Podman only; Docker is not a fallback.

## Ponytail discipline

- Load `ponytail`. Use the existing Dev Services/Testcontainers setup; do not add
  a database container, H2 or a new test framework.
- Run the smallest test that proves the change first; add only the cases the
  change needs.
- Keep CI minimal: the existing Podman socket plus `./mvnw verify -B`. Do not add
  matrices, extra services or Docker fallbacks.
- Never cut Podman-only guarantees, Ryuk handling or the tests that prove the
  behavior.
- End with what you skipped or did not check and the residual risk.

## Workflow

1. Confirm Podman is installed: `podman --version`.
2. Start the socket: `systemctl --user enable podman.socket --now`.
3. Load the environment: `source scripts/podman-env.sh` (or `../bgg-platform/scripts/podman-env.sh`).
4. Verify: `podman info` and `echo "$DOCKER_HOST"`.
5. Run tests:
   - all unit tests: `./mvnw test`
   - one test: `./mvnw test -Dtest=GreetingResourceTest`
   - JVM integration tests: `./mvnw verify -DskipITs=false`
   - native integration tests: `./mvnw verify -Dnative`
6. Check `podman ps` afterwards; Quarkus stops its Dev Services containers on shutdown.

## Key rules

- `DOCKER_HOST` must point at the Podman socket; Testcontainers uses that variable even though its error text mentions Docker.
- Rootless Podman requires `TESTCONTAINERS_RYUK_DISABLED=true`.
- `./mvnw package -DskipTests` does not need Podman; tests and native builds do.
- Use PostgreSQL through Dev Services; do not add H2 or a manual database container to make a test pass.
- Add a test dependency only when an existing library cannot prove the behavior, and report it.
- CI installs Podman and starts a socket; read `references/podman.md` for the workflow and CI snippet.
- Never suggest Docker as a workaround. Fix the Podman socket or Podman configuration instead.

## Troubleshooting

See `references/podman.md` for:

- `Previous attempts to find a Docker environment failed`
- socket paths and fallback service command
- short-name prompts from Podman
- GitHub Actions setup
