# Product stories

Pre-spec input for the `bgg` products service. Each file combines business
intent with technical notes. A story is not a SpecKit specification: the
`/speckit.specify` step turns it into a technology-agnostic `spec.md` in the
owning service repository.

## Ownership

- Epic and story files live in `bgg-platform/docs/stories/`.
- Feature specifications live in the owning service repository, for example
  `bgg/specs/NNN-feature/spec.md` in the sibling repository.
- OpenAPI contracts live in `bgg-platform/contracts/`.
- Human API docs live in `bgg-platform/docs/api/`.
- Cross-cutting decisions live in `bgg-platform/docs/adr/`.

## Lifecycle

| Status | Meaning |
| --- | --- |
| Draft | Written but not reviewed. |
| Ready | Reviewed; acceptance criteria and technical notes are complete. |
| Specified | `/speckit.specify` produced and reviewed the functional spec. |
| Planned | `/speckit.plan` produced the technical plan and contracts. |
| Implementing | `/speckit.tasks` exists and code work has started. |
| Done | Implementation, tests, contract, docs and review are complete. |

## Story template

Use [`TEMPLATE.md`](TEMPLATE.md). Name files `NNN-short-name.md` and use
`STORY-NNN` as the identifier. Keep one independently testable slice per story.

## Technical notes versus the functional spec

- The user story, business rules and acceptance criteria are the functional
  input.
- **Technical notes** are inputs for `/speckit.plan`. They cover endpoints,
  DTOs, persistence, migrations, security, errors, observability and tests.
- Do not copy technical notes into `spec.md`. SpecKit's quality checklist
  rejects implementation details in the functional specification.
- Update the OpenAPI contract before implementing behavior (constitution,
  principle III).

## SpecKit flow

1. Review the story and change its status to `Ready`.
2. In the owning service repository, run `/speckit.specify` with the story's
   user story, business rules and acceptance criteria. Keep implementation
   details out.
3. Review the generated `spec.md`; run `/speckit.clarify` if needed.
4. Run `/speckit.plan`. Point it at the story's technical notes and let it
   produce `plan.md`, `research.md`, `data-model.md`, `quickstart.md` and
   `contracts/`. Do not paste implementation details into `spec.md`.
5. Run `/speckit.tasks` and `/speckit.implement`.
6. Update the story status and add links to the generated spec, plan and tasks.

## Definition of Ready

- User story, business context and business rules are explicit.
- Acceptance criteria have stable IDs and Given/When/Then scenarios.
- Technical notes cover API, data, security, errors, observability and tests.
- Dependencies, assumptions, open questions and out-of-scope items are listed.
- Contract impact is identified.

## Definition of Done

- Functional spec, plan and tasks are reviewed and approved.
- Contract and human API docs reflect the behavior.
- Code, unit tests and integration tests pass with Podman.
- Security review is complete for auth, data, container or dependency changes.
- An ADR exists when the change is cross-cutting.
- The story links to the spec, plan, tasks and final evidence.

## Index

Epic: [Products catalog MVP](epic-products-catalog-mvp.md)

| Story | Title | Priority | Status |
| --- | --- | --- | --- |
| [STORY-001](001-catalog-persistence.md) | Catalog persistence and service baseline | P1 | Draft |
| [STORY-002](002-catalog-browse.md) | Public catalog browse | P1 | Draft |
| [STORY-003](003-catalog-search-filter.md) | Catalog search and filters | P1 | Draft |
| [STORY-004](004-product-detail.md) | Product detail | P1 | Draft |
| [STORY-005](005-admin-product-management.md) | Admin product management | P2 | Draft |
| [STORY-006](006-products-contracts-observability.md) | Contracts, docs and observability consolidation | P2 | Draft |

## References

- [Platform constitution](../../.specify/memory/constitution.md)
- [Agent guidance](../../AGENTS.md)
- [Architecture decisions](../adr/README.md)
