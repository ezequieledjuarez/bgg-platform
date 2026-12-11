# ADR 0004: Read/write database split deferred

## Status

Rejected for now. Revisit only when measured read contention cannot be solved
with indexes, caching or vertical scaling.

## Date

2026-12-10

## Context

The services could use separate databases for reads and writes to scale reads.
ADR 0001 defines the portfolio as a small demonstration, not a production
platform, and each service owns one PostgreSQL database. The products service is
read-heavy and could tolerate eventual consistency; auth and payments need
strong consistency and cannot accept stale reads.

Two different designs are often called a read/write split:

- Two independent writable databases with application dual-write.
- One primary database plus streaming read replicas.

## Decision

- Keep one PostgreSQL database per service as the single source of truth. Do not
  split reads and writes now.
- Reject two independent writable databases with dual-write: they diverge, have
  no shared transaction and silently lose consistency.
- Defer a primary plus streaming replica. If it is ever adopted, start with the
  products service and only after measuring read contention. Reads of catalog
  data may go to the replica, but writes and read-after-write must go to the
  primary. Auth and payments keep reading from the primary.
- When a replica is adopted, Flyway runs only against the primary, tests use the
  primary, and a configuration flag keeps dev/test on one database.

## Consequences

- Transactions, migrations, backups and tests stay simple, and no service has to
  handle replication lag.
- Read scaling must come first from query and index optimization, caching or
  vertical scaling.
- The platform does not demonstrate read replicas. That is an accepted limit for
  a portfolio that prioritizes clarity over production-scale infrastructure.
- Revisit when read load or contention is measured, or when a service explicitly
  needs a read-replica exercise.

## Alternatives considered

- Two writable databases with dual-write: rejected as an anti-pattern.
- Primary plus streaming replica now: deferred because it adds datasource
  routing, replication lag, failover, migration ordering, Podman/test complexity
  and operational cost without a measured need.
- Optimize queries, add indexes or caching first: preferred before any replica.

## References

- [`AGENTS.md`](../../AGENTS.md)
- [`docs/adr/0001-microservices-and-podman.md`](0001-microservices-and-podman.md)
- [`docs/adr/0003-controller-service-repository.md`](0003-controller-service-repository.md)
