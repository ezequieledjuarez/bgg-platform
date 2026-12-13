# STORY-002 — Public catalog browse

| Field | Value |
| --- | --- |
| ID | STORY-002 |
| Epic | [EPIC-PRODUCTS-CATALOG-MVP](epic-products-catalog-mvp.md) |
| Service | `bgg` |
| Priority | P1 |
| Status | Done |
| Depends on | [STORY-001](001-catalog-persistence.md) |
| Contract | `contracts/products.yaml` (browse subset; consolidated in STORY-006) |
| Spec | `bgg/specs/002-catalog-browse/spec.md` |
| Plan | `bgg/specs/002-catalog-browse/plan.md` |
| Tasks | `bgg/specs/002-catalog-browse/tasks.md` |

## Context

Visitors need a first public read path to discover the catalog. This story adds a
paginated list of active products and the HTTP error shape that later public and
admin endpoints reuse.

## User story

As a visitor, I want to browse the active catalog page by page so that I can
discover board games without signing in.

## Business rules

- Only `active=true` products appear in public results.
- Pagination is 0-based; `size` defaults to 20 and is limited to 100.
- The default sort is `name`.
- Allowed sorts: `name`, `price_asc`, `price_desc`, `newest`.
- An empty result page is a successful `200` response with an empty `content`
  array.
- Invalid pagination or sort values return `400` as problem details.

## Acceptance criteria

### AC-001 — Browse active products

**Given** active and inactive products exist,
**When** a visitor calls `GET /api/v1/products`,
**Then** the response is `200` and contains only active products ordered by
name, with pagination metadata.

### AC-002 — Pagination

**Given** more active products than the requested page size,
**When** a visitor requests page `0` and then page `1`,
**Then** each response contains the correct slice and consistent
`totalElements` and `totalPages`.

### AC-003 — Page size boundary

**Given** a request with `size=101` or `page=-1`,
**When** the visitor calls the catalog,
**Then** the response is `400 application/problem+json` with a validation
message and no product data.

### AC-004 — Sort values

**Given** a request with `sort=price_asc`, `price_desc` or `newest`,
**When** the visitor calls the catalog,
**Then** results follow the requested order.

**Given** an unsupported sort value,
**When** the visitor calls the catalog,
**Then** the response is `400` problem details.

### AC-005 — Empty page

**Given** no active products match the request,
**When** the visitor calls the catalog,
**Then** the response is `200` with an empty `content` array and zero totals.

### AC-006 — Summary shape

**Given** a successful catalog response,
**When** a consumer reads a product summary,
**Then** it contains `id`, `slug`, `name`, `price`, `stock`, `publisher`,
`publicationYear`, `minPlayers`, `maxPlayers`, `playingTimeMinutes`,
`weightGrams`, `language`, `categories` and `tags`.

## Technical notes

### Architecture and packages

- `controller/ProductController` at `/api/v1/products`.
- `service/ProductService` and `service/ProductServiceImpl`.
- `repository/ProductRepository` and `ProductRepositoryImpl`.
- `dto/ProductSummaryResponse` and `dto/PageResponse<T>`.
- `mapper/ProductMapper` converts `Product` to `ProductSummaryResponse`.
- `exception/ApiException` and `exception/ApiExceptionMapper` produce RFC 7807
  responses.

The controller imports only the service, DTOs and the exception type. It never
imports the repository, model or Panache.

### Dependencies

Add `quarkus-hibernate-validator` for request validation if it is not already
present. No other dependency is required. The plan parses `page`/`size` query
strings in the service and validates the sort whitelist explicitly, so no
validator dependency is added.

### Configuration

No new property is required. The existing datasource and Flyway configuration
from STORY-001 applies.

### Database and Flyway

No schema change. Browse uses the indexes created in STORY-001.

### Models and repositories

Add to `ProductRepository`:

- `Page<Product> findActivePage(int page, int size, String sort)`

Implementation with Panache:

- Query: `active = true`.
- Sort mapping:
  - `name` -> `lower(name) asc, id asc`
  - `price_asc` -> `price asc, id asc`
  - `price_desc` -> `price desc, id asc`
  - `newest` -> `created_at desc, id desc`
- Use `PanacheQuery.page(page, size)` and `count()` for totals.
- Return a small `PageResult<Product>` or equivalent internal type; do not leak
  Panache types to the service.

### API

`GET /api/v1/products`

Query parameters:

| Name | Type | Default | Rules |
| --- | --- | --- | --- |
| `page` | integer | `0` | `>= 0` |
| `size` | integer | `20` | `1..100` |
| `sort` | string | `name` | `name`, `price_asc`, `price_desc`, `newest` |

Response `200`:

```json
{
  "content": [
    {
      "id": 1,
      "slug": "catan",
      "name": "Catan",
      "price": 39.95,
      "stock": 12,
      "publisher": "Kosmos",
      "publicationYear": 1995,
      "minPlayers": 3,
      "maxPlayers": 4,
      "playingTimeMinutes": 60,
      "weightGrams": 1500,
      "language": "es",
      "categories": ["estrategia"],
      "tags": ["clasico"]
    }
  ],
  "page": 0,
  "size": 20,
  "totalElements": 1,
  "totalPages": 1
}
```

### Errors

- `400 application/problem+json` for invalid `page`, `size` or `sort`.
- Problem detail fields: `type`, `title`, `status`, `detail`, `instance`.
- A validation problem may include an `errors` array with `field` and `message`.

### Security

Public endpoint; no token is required.

### Observability

No new metric is required. The existing HTTP metrics from Micrometer cover the
endpoint. Logs must not include full request bodies.

### Tests

- `ProductControllerTest` (`@QuarkusTest`, RestAssured):
  - Default browse returns active products only.
  - Pagination slices are correct.
  - Each supported sort is applied.
  - `page=-1` and `size=101` return `400`.
  - Unsupported sort returns `400`.
  - Empty result returns `200` with empty `content`.
  - Summary fields match the contract.
- Run with `source scripts/podman-env.sh && ./mvnw test`.

## Out of scope

- Search and filters (STORY-003).
- Product detail (STORY-004).
- Admin listing or writes.
- Full-text ranking or fuzzy matching.

## Assumptions

- `page` is 0-based.
- `price` is serialized as a JSON number with two decimals.
- Missing optional product fields serialize as `null` or empty collections.

## Open questions

None.

## Ponytail limits

- `// ponytail: no custom metrics or caching, add when catalog latency is measured`
- `// ponytail: no ETag or conditional requests, add when clients need caching`

## Traceability

- Spec: `bgg/specs/002-catalog-browse/spec.md`
- Plan: `bgg/specs/002-catalog-browse/plan.md`
- Tasks: `bgg/specs/002-catalog-browse/tasks.md`
- Contract: `contracts/products.yaml` (browse subset; consolidated in STORY-006)
- Evidence: `./mvnw clean test` green (28 tests: 13 repository, 12 controller, 3 platform endpoints); dev browse returns 49 active products, `price_desc` order is correct, `size=101` returns `400 application/problem+json` with `instance` and field error; `/q/openapi` exposes `/api/v1/products`; contract lint clean
