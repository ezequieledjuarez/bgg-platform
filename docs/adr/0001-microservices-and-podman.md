# ADR 0001: Separate microservices, Podman-only, REST first

## Status

Accepted.

## Context

The portfolio demonstrates a small e-commerce system rather than a production platform. Services need to be independently understandable and deployable, while local development must avoid Docker.

## Decision

- One Git repository and one bounded context per service: products, auth, payments, then more.
- Each service owns its PostgreSQL database and Flyway history.
- Synchronous REST between services initially; introduce events only when payments needs them.
- Keycloak/OIDC is the identity provider; every service validates bearer tokens.
- Podman is the only container runtime, locally and in CI. Testcontainers/Dev Services connect through the Podman socket.
- Shared agent skills and OpenAPI contracts live in `bgg-platform`.

## Consequences

- More repositories and duplicated build scaffolding; mitigated by the `quarkus-service-scaffold` skill.
- No cross-service transactions or joins; integration is explicit over HTTP.
- CI must install and start Podman instead of relying on a Docker daemon.
