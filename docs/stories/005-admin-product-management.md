# STORY-005 — Admin product management

| Field | Value |
| --- | --- |
| ID | STORY-005 |
| Epic | [EPIC-PRODUCTS-CATALOG-MVP](epic-products-catalog-mvp.md) |
| Service | `bgg` |
| Priority | P2 |
| Status | Done |
| Depends on | [STORY-001](001-catalog-persistence.md) |
| Contract | `contracts/products.yaml` v0.4.0 (admin subset; consolidated in STORY-006) |
| Spec | `bgg/specs/005-admin-product-management/spec.md` |
| Plan | `bgg/specs/005-admin-product-management/plan.md` |
| Tasks | `bgg/specs/005-admin-product-management/tasks.md` |

## Context

The catalog needs a protected administrative path to create and maintain
products. Identity is owned by Keycloak, so `bgg` must authorize requests from
the JWT instead of storing an admin flag.

## User story

As a catalog administrator, I want to create, edit, list and archive products so
that the public catalog stays accurate without direct database access.

## Business rules

- Admin endpoints require a bearer token with the Keycloak realm role
  `catalog-admin`.
- Missing or invalid credentials return `401`; an authenticated user without the
  role returns `403`.
- SKU and slug are unique across all products, active or inactive.
- A product can have many categories and many tags; language is single-valued.
- Archive is a soft delete (`active=false`); there is no hard delete.
- Reactivation uses `PUT` with `active=true`.
- The admin list includes inactive products.
- No optimistic locking in the MVP; concurrent edits are last-write-wins.
- No local user or admin table is added to the products database.

## Acceptance criteria

### AC-001 — Create a product

**Given** an authenticated caller with `catalog-admin` and a valid request,
**When** the caller posts a new product,
**Then** the response is `201` with the created admin representation.

### AC-002 — Validation

**Given** a request with a blank name, invalid slug, negative price, negative
stock, non-positive weight or `minPlayers > maxPlayers`,
**When** the caller submits it,
**Then** the response is `400 application/problem+json` with field errors and no
product is created.

### AC-003 — Duplicate SKU or slug

**Given** an existing SKU or slug,
**When** the caller creates another product with it,
**Then** the response is `409 application/problem+json`.

### AC-004 — Update a product

**Given** an existing product and a valid replacement request,
**When** the admin updates it,
**Then** the response is `200` with the updated representation and the public
read paths reflect the change.

### AC-005 — Archive a product

**Given** an active product,
**When** the admin sends `DELETE /api/v1/admin/products/{id}`,
**Then** the response is `204`, the product remains stored with
`active=false`, and public endpoints no longer return it.

**Given** the same product is archived again,
**When** the admin repeats the request,
**Then** the response is `204` and no other product changes.

### AC-006 — Reactivate a product

**Given** an archived product,
**When** the admin updates it with `active=true`,
**Then** the product becomes visible again on public read paths.

### AC-007 — Admin list and detail

**Given** active and inactive products,
**When** the admin lists products,
**Then** the response includes both states with pagination.

**Given** a known or unknown product id,
**When** the admin requests its detail,
**Then** the response is `200` or `404` respectively.

### AC-008 — Authorization

**Given** no token,
**When** any `/api/v1/admin/products` endpoint is called,
**Then** the response is `401`.

**Given** a valid token without `catalog-admin`,
**When** an admin endpoint is called,
**Then** the response is `403`.

**Given** a valid token with `catalog-admin`,
**When** an admin endpoint is called,
**Then** the request proceeds to validation and business logic.

## Technical notes

### Architecture and packages

- `controller/AdminProductController` at `/api/v1/admin/products`.
- `service/AdminProductService` and `AdminProductServiceImpl`.
- Reuse `ProductRepository` and extend it with admin queries.
- `dto/ProductCreateRequest`, `dto/ProductUpdateRequest`,
  `dto/ProductAdminResponse`.
- Extend `ProductMapper` with admin conversions.
- `@RolesAllowed("catalog-admin")` on the admin controller class or methods.
- `@Transactional` only on write methods of `AdminProductServiceImpl`.

The controller imports only the service, DTOs, exception type and
`jakarta.annotation.security.RolesAllowed`.

### Dependencies

Add to `bgg/pom.xml`:

- `quarkus-oidc`
- `quarkus-hibernate-validator`
- `quarkus-test-security` (test scope)

`quarkus-hibernate-validator` may already be added by STORY-002.

### Configuration

Add to `bgg/src/main/resources/application.properties`:

```properties
quarkus.oidc.client-id=bgg
quarkus.oidc.roles.role-claim-path=realm_access/roles
%dev.quarkus.oidc.auth-server-url=http://localhost:8180/realms/bgg
%prod.quarkus.oidc.auth-server-url=${OIDC_AUTH_SERVER_URL}
%test.quarkus.oidc.enabled=false
```

Production must provide `OIDC_AUTH_SERVER_URL`. The `test` profile disables
OIDC and uses `@TestSecurity` instead of contacting Keycloak.

### Database and Flyway

No schema change. Unique constraints on `sku` and `slug` enforce uniqueness at
the database boundary; the service still checks first to return a clean `409`.

### Models and repositories

Add to `ProductRepository`:

- `Page<Product> findAdminPage(int page, int size, String sort)`
- `Optional<Product> findById(Long id)`
- `boolean existsBySkuAndIdNot(String sku, Long id)`
- `boolean existsBySlugAndIdNot(String slug, Long id)`
- `Product save(Product product)`
- `void archive(Product product)`

The admin list includes active and inactive products. The default sort is
`name`; allowed sorts are `name`, `price_asc`, `price_desc`, `newest`.

### API

| Method | Path | Success |
| --- | --- | --- |
| `GET` | `/api/v1/admin/products?page=0&size=20&sort=name` | `200` page of `ProductAdminResponse` |
| `GET` | `/api/v1/admin/products/{id}` | `200 ProductAdminResponse` |
| `POST` | `/api/v1/admin/products` | `201 ProductAdminResponse` |
| `PUT` | `/api/v1/admin/products/{id}` | `200 ProductAdminResponse` |
| `DELETE` | `/api/v1/admin/products/{id}` | `204` |

Request fields for create and update:

- `sku` (required, pattern `[A-Za-z0-9][A-Za-z0-9_-]{0,63}`)
- `slug` (required, pattern `[a-z0-9]+(?:-[a-z0-9]+)*`, max 160)
- `name` (required, max 200)
- `description` (optional, max 10000)
- `price` (required, `>= 0`, max 2 decimals)
- `stock` (required, `>= 0`)
- `publisher` (optional, max 120)
- `publicationYear` (optional, `>= 1000` and `<= current year + 1`)
- `minPlayers` (optional, `> 0`)
- `maxPlayers` (optional, `> 0`, `>= minPlayers`)
- `playingTimeMinutes` (optional, `> 0`)
- `weightGrams` (required, `> 0`)
- `language` (optional, max 40)
- `categories` (optional set; each value trimmed, non-blank, max 80)
- `tags` (optional set; each value trimmed, non-blank, max 60)
- `active` (create defaults to `true`; update requires the final state)

Validation is performed with Jakarta Validation annotations plus a service-level
check for cross-field rules (`minPlayers <= maxPlayers`, publication year bound,
trimmed collection values). Validation failures return `400` problem details.

### Errors

- `400 application/problem+json`: validation or malformed input.
- `401 application/problem+json`: missing or invalid bearer token.
- `403 application/problem+json`: valid token without `catalog-admin`.
- `404 application/problem+json`: unknown product id.
- `409 application/problem+json`: duplicate SKU or slug.

### Security

- Keycloak is the identity provider; `bgg` is an OIDC resource server.
- The required role is the realm role `catalog-admin`.
- Do not accept a client-supplied role header or query parameter.
- Do not add an `is_admin` column or a local admin table.
- Declare the `bearerAuth` HTTP bearer scheme with a small OpenAPI
  configuration and reference it from admin operations, so `/q/openapi` can be
  compared with `contracts/products.yaml`.
- Unit and controller tests use `@TestSecurity`:
  - authorized: `@TestSecurity(user = "admin", roles = "catalog-admin")`
  - forbidden: `@TestSecurity(user = "user", roles = "user")`
  - unauthenticated: no annotation.
- Real Keycloak integration is deferred to an integration test or manual smoke
  test.

### Local Keycloak

Add `bgg-platform/keycloak/realm-bgg.json` with:

- Realm `bgg`.
- Public client `bgg` with direct access grants enabled for local development.
- Realm role `catalog-admin`.
- Local-only user `catalog-admin` with password `catalog-admin` and the
  `catalog-admin` realm role.

Update `bgg-platform/compose.yaml`:

- Keycloak command: `start-dev --http-port=8180 --import-realm`.
- Mount `./keycloak/realm-bgg.json` at
  `/opt/keycloak/data/import/realm-bgg.json:ro`.

Development flow:

```bash
source scripts/podman-env.sh
podman compose up -d
# obtain a token from http://localhost:8180/realms/bgg
```

Re-import after changing the realm with:

```bash
podman compose down -v
podman compose up -d
```

The local credentials are development-only and must never be used in
production.

### Observability

No custom metric is required. Existing HTTP metrics include admin endpoints.
Logs must not include tokens, passwords or full request bodies.

### Tests

- `AdminProductControllerTest` (`@QuarkusTest`, `@TestSecurity`):
  - Create, list, detail, update, archive and reactivate.
  - Admin list includes inactive products.
  - Duplicate SKU and slug return `409`.
  - Invalid payloads return `400` with field errors; malformed JSON, wrong
    field types and empty bodies return `400 application/problem+json`.
  - Unknown id returns `404`.
  - No token returns `401`.
  - Wrong role returns `403`.
- `ProductRepositoryTest` additions:
  - Admin page includes inactive products.
  - Uniqueness checks exclude the current product on update.
- Run with `source scripts/podman-env.sh && ./mvnw test`.

## Out of scope

- Role or user administration.
- Audit trail or change history.
- Hard delete.
- Optimistic locking or conflict resolution.
- Bulk import or export.
- Full Keycloak integration tests in CI.

## Assumptions

- `catalog-admin` is a realm role, not a client role.
- One admin role covers the entire products service.
- Categories and tags may be empty; values are case-sensitive as stored.
- `PUT` replaces the full product representation.

## Open questions

None.

## Ponytail limits

- `// ponytail: no optimistic locking, add when concurrent admin edits become real`
- `// ponytail: no audit log, add when regulatory or operational traceability requires it`
- `# ponytail: dev-only Keycloak realm and credentials, replace with managed production configuration`
- `// ponytail: no real Keycloak integration test in CI, add when auth regressions justify a containerized IdP test`
- `# ponytail: bearer audience is not enforced; add quarkus.oidc.token.audience and a Keycloak audience mapper when multiple clients share the realm`

## Traceability

- Spec: `bgg/specs/005-admin-product-management/spec.md`
- Plan: `bgg/specs/005-admin-product-management/plan.md`
- Tasks: `bgg/specs/005-admin-product-management/tasks.md`
- Contract: `contracts/products.yaml` v0.4.0 (admin subset; consolidated in STORY-006)
- Evidence: `./mvnw clean verify` green (60 tests: 3 platform endpoints, 23 product controller, 19 repository, 15 admin controller); real Keycloak `catalog-admin` token against dev: create `201`, update `200` with a new `updatedAt`, duplicate SKU `409`, invalid payload, malformed JSON and empty body `400 application/problem+json`, no token `401 application/problem+json`, archive `204`, repeated archive `204`, admin detail and list still return the archived product, public read after archive `404`, reactivate `200` and public read `200`; wrong field type `400` and wrong-role `403` are covered by `AdminProductControllerTest`; security review found no Critical, High or Medium issues; `/q/openapi` exposes `bearerAuth` and the five admin operations; contract lint clean
