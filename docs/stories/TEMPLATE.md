# STORY-NNN — [Short title]

| Field | Value |
| --- | --- |
| ID | STORY-NNN |
| Epic | EPIC-ID |
| Service | `bgg` |
| Priority | P1 |
| Status | Draft |
| Depends on | STORY-NNN or none |
| Contract | `contracts/[context].yaml` |
| Spec | Pending |
| Plan | Pending |
| Tasks | Pending |

## Context

[Problem, user need and why this slice matters. Keep it short.]

## User story

As a [actor], I want [capability], so that [value].

## Business rules

- [Rule with a testable outcome.]
- [Rule about boundaries, permissions or data ownership.]

## Acceptance criteria

### AC-001 — [Short name]

**Given** [initial state],
**When** [action],
**Then** [observable outcome].

### AC-002 — [Short name]

**Given** [initial state],
**When** [action],
**Then** [observable outcome].

## Technical notes

> Inputs for `/speckit.plan`. Do not copy these details into `spec.md`.

### Architecture and packages

- Service: `bgg`
- Packages: `controller`, `service`, `repository`, `model`, `dto`, `mapper`,
  `exception`
- Flow: `Controller -> Service -> Repository`

### Dependencies

- [New Quarkus extension or existing dependency.]
- [Why the dependency is required.]

### Configuration

- [Properties, profiles and environment variables.]

### Database and Flyway

- [Tables, columns, constraints, indexes and migration name.]
- [Seed behavior for dev/test; no production seed.]

### Models and repositories

- [Model and field mapping.]
- [Repository methods and ownership of Panache.]

### API

- [Method, path, request, response and status codes.]
- [Validation and pagination.]

### Errors

- [RFC 7807 problem details and status mapping.]

### Security

- [Authentication, authorization and token requirements.]

### Observability

- [Health, metrics, OpenAPI and logging impact.]

### Tests

- [Unit tests.]
- [Integration tests and Podman requirements.]
- [Contract tests.]

## Out of scope

- [Explicitly excluded behavior.]

## Assumptions

- [Assumption made for this slice.]

## Open questions

- [ ] [Question that must be resolved before Ready.]

## Ponytail limits

- `// ponytail: [limit], [when to upgrade]`

## Traceability

- Spec: Pending
- Plan: Pending
- Tasks: Pending
- Contract: Pending
- Evidence: Pending
