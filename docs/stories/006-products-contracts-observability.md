# STORY-006 — Contracts, docs and observability consolidation

| Field | Value |
| --- | --- |
| ID | STORY-006 |
| Epic | [EPIC-PRODUCTS-CATALOG-MVP](epic-products-catalog-mvp.md) |
| Service | `bgg` and `bgg-platform` |
| Priority | P2 |
| Status | Done |
| Depends on | [STORY-001](001-catalog-persistence.md) through [STORY-005](005-admin-product-management.md) |
| Contract | `contracts/products.yaml` v0.4.0 |
| Spec | `bgg/specs/006-products-contracts-observability/spec.md` |
| Plan | `bgg/specs/006-products-contracts-observability/plan.md` |
| Tasks | `bgg/specs/006-products-contracts-observability/tasks.md` |

## Context

After the public and admin paths exist, consumers need one authoritative OpenAPI
contract, human documentation and evidence that the required platform endpoints
are present. This story consolidates those artifacts without changing product
behavior.

## User story

As a platform consumer and operator, I want a single products contract,
documented API and verified observability endpoints so that integration and
monitoring do not depend on reading source code.

## Business rules

- `contracts/products.yaml` is the authoritative OpenAPI contract for the
  products API.
- `docs/api/products.md` is derived from the contract and never contradicts it.
- The contract documents public and admin paths, request and response schemas,
  pagination, filters, security and RFC 7807 errors.
- The contract is validated before it is considered complete.
- The service exposes health, metrics, OpenAPI and Swagger UI.
- No product behavior, schema or endpoint is added or changed in this story.

## Acceptance criteria

### AC-001 — Complete contract

**Given** the implemented products API,
**When** a reviewer reads `contracts/products.yaml`,
**Then** every public and admin operation, request, response, status code,
security requirement and error schema is present.

### AC-002 — Contract validation

**Given** the contract file,
**When** the OpenAPI validator runs,
**Then** the document is valid OpenAPI 3.1 with no unresolved references.

### AC-003 — Human documentation

**Given** the validated contract,
**When** a reviewer reads `docs/api/products.md`,
**Then** the documented paths, fields, filters, auth and errors match the
contract.

### AC-004 — Contract tests

**Given** the running application,
**When** the contract/OpenAPI tests run,
**Then** the application's `/q/openapi` document exposes the expected paths,
operations and bearer security scheme. Schema completeness is validated against
`contracts/products.yaml`, not inferred from every generated schema.

### AC-005 — Observability endpoints

**Given** a running application,
**When** an operator calls `/q/health`, `/q/metrics`, `/q/openapi` and
`/q/swagger-ui`,
**Then** each endpoint responds as expected.

### AC-006 — No behavior change

**Given** the application before and after this story,
**When** the public and admin test suites run,
**Then** all existing behavior and status codes remain unchanged.

## Technical notes

### Architecture and packages

No new production package is required. Test additions may live in
`src/test/java/org/ecommerce/bgg/contract/`.

### Dependencies

No new production dependency. Contract validation may use the existing
contract-generator tooling or a test-only validator; do not add a production
dependency.

### Configuration

No new property. The OpenAPI and Swagger UI paths are the Quarkus defaults:

- `/q/openapi`
- `/q/swagger-ui`

### Database and Flyway

No schema change.

### Models and repositories

No model or repository change.

### API contract

`contracts/products.yaml` must document:

- `GET /api/v1/products`
  - `page`, `size`, `sort`, `q`, `category`, `tag`, `language`, `minPrice`,
    `maxPrice`, `players`, `year`
  - `200 ProductSummaryPage`
  - `400 ProblemDetail`
- `GET /api/v1/products/{slug}`
  - `200 ProductDetail`
  - `404 ProblemDetail`
- `GET /api/v1/admin/products`
  - bearer security
  - `page`, `size`, `sort`
  - `200 ProductAdminPage`
  - `400`, `401`, `403`
- `GET /api/v1/admin/products/{id}`
  - `200 ProductAdmin`
  - `401`, `403`, `404`
- `POST /api/v1/admin/products`
  - `201 ProductAdmin`
  - `400`, `401`, `403`, `409`
- `PUT /api/v1/admin/products/{id}`
  - `200 ProductAdmin`
  - `400`, `401`, `403`, `404`, `409`
- `DELETE /api/v1/admin/products/{id}`
  - `204`
  - `401`, `403`, `404`

Schemas must include:

- `ProductSummary`
- `ProductDetail`
- `ProductAdmin`
- `ProductCreateRequest`
- `ProductUpdateRequest`
- `ProductSummaryPage`
- `ProductAdminPage`
- `ProblemDetail`
- `FieldError`

Security scheme:

```yaml
components:
  securitySchemes:
    bearerAuth:
      type: http
      scheme: bearer
      bearerFormat: JWT
```

Admin operations reference `bearerAuth`; public operations do not. The required
role `catalog-admin` is documented in the operation description because OpenAPI
does not model role requirements directly.

### Errors

All error responses use `application/problem+json` with `type`, `title`,
`status`, `detail` and `instance`; validation errors include an `errors` array
of `{field, message}`.

### Security

The contract documents the bearer scheme and the `catalog-admin` role for admin
operations. No token example with a real signature is committed.

### Observability

Verify:

- `/q/health` returns `200`.
- `/q/metrics` exposes HTTP metrics.
- `/q/openapi` returns a valid OpenAPI document.
- `/q/swagger-ui` serves the UI.

### Tests

- `ProductsOpenApiTest` (`@QuarkusTest`):
  - Fetches `/q/openapi`.
  - Asserts public and admin paths and operations exist.
  - Asserts the `bearerAuth` security scheme exists and admin operations use it.
  - Does not assert every generated schema property; the contract file owns
    schema completeness.
- `PlatformEndpointsTest` (existing, extended):
  - `/q/health`, `/q/metrics`, `/q/openapi` and `/q/swagger-ui` return success.
- Contract validation:
  - Redocly lint over `contracts/products.yaml`; the service test suite does not
    read the sibling platform checkout, so `bgg` CI stays self-contained.
- Run with `source scripts/podman-env.sh && ./mvnw test`.

## Out of scope

- New endpoints, fields or behavior.
- Generated client SDKs.
- API versioning beyond `/api/v1`.
- External documentation hosting.
- Production Keycloak configuration.

## Assumptions

- The existing Quarkus OpenAPI extension produces a document compatible with the
  hand-written contract.
- The contract is OpenAPI 3.1.
- Human docs are maintained manually from the contract by `api-documenter`.

## Open questions

None.

## Ponytail limits

- `// ponytail: contract tests assert paths, operations and security scheme, not every schema property; add full schema diffing when clients are generated`
- `// ponytail: no generated client SDKs, add when an external consumer needs them`

## Traceability

- Spec: `bgg/specs/006-products-contracts-observability/spec.md`
- Plan: `bgg/specs/006-products-contracts-observability/plan.md`
- Tasks: `bgg/specs/006-products-contracts-observability/tasks.md`
- Contract: `contracts/products.yaml` v0.4.0 (complete public and admin surface)
- Docs: `docs/api/products.md`
- Evidence: `npx --yes @redocly/cli lint contracts/products.yaml` clean; `./mvnw clean verify` green (65 tests: 4 platform endpoints, 4 OpenAPI contract, 23 product controller, 19 repository, 15 admin controller); dev smoke returned `200` for `/q/health`, `/q/metrics`, `/q/openapi` and `/q/swagger-ui`, public browse `200`, admin list without a token `401`, admin list with a real Keycloak `catalog-admin` token `200`; runtime `/q/openapi` exposes 4 paths, 7 operations and the `bearerAuth` HTTP bearer JWT scheme, with `bearerAuth` on all five admin operations and none on public operations
