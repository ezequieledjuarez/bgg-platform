# ADR 0002: Documentation agents and per-repo Engram memory

## Status

Accepted.

## Date

2026-12-10

## Context

The portfolio already has `contract-generator` for OpenAPI contracts and ADR
0001 for architecture. API documentation and decision rationale were not
consistently updated after changes. Engram is installed and working, but it was
configured only in the older `boardgame-app` VS Code workspace, not in OpenCode.

## Decision

- Add `api-documenter` as a subagent that owns `docs/api/<context>.md` and
  consumes `contracts/<context>.yaml`. `contract-generator` remains the single
  owner of the OpenAPI contracts.
- Add `decision-documenter` as a subagent that owns `docs/adr/NNNN-*.md` and
  updates `docs/adr/README.md`.
- Keep files as the source of truth. Enable Engram per repository through
  `opencode.json` with `ENGRAM_PROJECT` (`bgg`, `bgg-platform`, future service
  ids). Engram is used for context and recovery, not as the only record.
- Both agents follow the Ponytail ruleset and do not edit production code or
  contracts.

## Consequences

- API and decision docs have explicit owners and a repeatable flow.
- Documentation can lag code if the agents are not run; the workflow must
  include them.
- Engram adds a machine-specific executable path and a local dependency; the
  repositories still work without it.
- The OpenAPI contract remains authoritative for API shape. Human docs link to
  it and report drift instead of becoming a second schema source.

## Alternatives considered

- Extend `contract-generator` to also write human docs; rejected to keep
  contract ownership single-purpose.
- Use a single chronological decision log; rejected in favor of ADRs with an
  index.
- Enable Engram globally; rejected to keep project names explicit per
  repository.

## References

- [`AGENTS.md`](../../AGENTS.md)
- [`contracts/README.md`](../../contracts/README.md)
- [`docs/api/README.md`](../api/README.md)
- [`docs/adr/README.md`](README.md)
