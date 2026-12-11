# ADR 0003: Controller → Service → Repository with model/DTO separation

## Status

Accepted.

## Date

2026-12-10

## Context

The generated scaffold and the earliest skills used Panache active record from
the HTTP resource and left the service and repository layers optional. That made
HTTP code own persistence decisions, mixed database entities with API payloads,
and gave each service a different internal shape. The portfolio needs the same
structure in every service so code is predictable to read, test and review.

## Decision

- Every service contains its own domain. Models, DTOs, repositories and services
  are never shared between services.
- Organize each service by layer: `controller/`, `service/`, `repository/`,
  `model/`, `dto/`, `mapper/`, `exception/`.
- The flow is `Controller -> Service -> Repository`. A controller imports only
  the service interface and DTOs; it never imports a repository, model or
  Panache. A repository never imports a service or DTO.
- Services are interfaces with `*ServiceImpl` implementations. Repositories are
  interfaces with `*RepositoryImpl` implementations.
- `model/` maps the database; `dto/` maps the API. The `mapper/` package is the
  only place that converts `model <-> dto`, and models never leave the service
  or repository.
- `@Transactional` belongs to write methods of `*ServiceImpl`, not controllers or
  repositories.
- Keep Panache behind `*RepositoryImpl`; use `PanacheEntityBase` models with
  explicit identity IDs and Flyway-owned migrations.

## Consequences

- Each domain has one predictable shape, and HTTP, business rules and
  persistence can change independently.
- Reviewers can check dependency direction mechanically, and API payloads cannot
  accidentally serialize JPA state.
- More files and interfaces per domain than one active-record class. This is
  accepted because the portfolio requires the explicit layering.
- Tests exercise HTTP through the controller or behavior through the service;
  repository internals stay hidden.
- Trivial operational endpoints with no domain (for example `/api/ping`) may
  skip service and repository without breaking the rule.

## Alternatives considered

- Keep optional active-record resources: rejected because it produces
  inconsistent services and leaks models into the API.
- Organize packages by feature: rejected because each service is one bounded
  context, so layer packages are simpler and match the existing repositories.
- Use `*Implementation` suffixes: rejected in favor of the shorter `*Impl`,
  consistent with common Java convention.

## References

- [`AGENTS.md`](../../AGENTS.md)
- [`docs/adr/0001-microservices-and-podman.md`](0001-microservices-and-podman.md)
- [`quarkus-api-endpoint`](../../.opencode/skills/quarkus-api-endpoint/SKILL.md)
- [`quarkus-persistence-migration`](../../.opencode/skills/quarkus-persistence-migration/SKILL.md)
