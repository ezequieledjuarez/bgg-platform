# STORY-004 — Product detail

| Field | Value |
| --- | --- |
| ID | STORY-004 |
| Epic | [EPIC-PRODUCTS-CATALOG-MVP](epic-products-catalog-mvp.md) |
| Service | `bgg` |
| Priority | P1 |
| Status | Done |
| Depends on | [STORY-001](001-catalog-persistence.md) |
| Contract | `contracts/products.yaml` (detail subset; consolidated in STORY-006) |
| Spec | `bgg/specs/004-product-detail/spec.md` |
| Plan | `bgg/specs/004-product-detail/plan.md` |
| Tasks | `bgg/specs/004-product-detail/tasks.md` |

## Context

A visitor who finds a game in the catalog needs a stable detail page to inspect
its description, price, availability and attributes before deciding to continue.

## User story

As a visitor, I want to open a product by its public slug so that I can inspect
its full catalog information.

## Business rules

- The public identifier is the product `slug`.
- Only `active=true` products are visible publicly.
- An unknown slug and an inactive product both return `404` so inactive data is
  not disclosed.
- The detail includes the full public attributes and current stock.
- SKU remains an internal/admin field and is not exposed publicly.

## Acceptance criteria

### AC-001 — Active product detail

**Given** an active product with a known slug,
**When** a visitor calls `GET /api/v1/products/{slug}`,
**Then** the response is `200` and contains the product's public fields,
description, stock, categories and tags.

### AC-002 — Unknown slug

**Given** no product with the requested slug,
**When** a visitor calls the detail endpoint,
**Then** the response is `404 application/problem+json` with no product data.

### AC-003 — Inactive product

**Given** a product with `active=false`,
**When** a visitor calls its detail endpoint,
**Then** the response is `404` and no inactive product data is disclosed.

### AC-004 — Detail shape

**Given** a successful detail response,
**When** a consumer reads it,
**Then** it contains `id`, `slug`, `name`, `description`, `price`, `stock`,
`publisher`, `publicationYear`, `minPlayers`, `maxPlayers`,
`playingTimeMinutes`, `weightGrams`, `language`, `categories` and `tags`.

## Technical notes

### Architecture and packages

- Add `GET /api/v1/products/{slug}` to `ProductController`.
- Add `ProductService.findPublicBySlug(String slug)`.
- Use `ProductRepository.findActiveBySlug(String slug)` from STORY-001.
- Add `dto/ProductDetailResponse`.
- Extend `ProductMapper` with `toDetail(Product)`.
- Throw `ApiException` with status `404` when the product is absent or inactive.

### Dependencies

No new dependency.

### Configuration

No new property.

### Database and Flyway

No schema change. The unique `slug` index from STORY-001 supports the lookup.

### Models and repositories

- `findActiveBySlug` queries `slug = :slug and active = true`.
- The repository returns `Optional<Product>`.
- The service maps absence to a `404` problem detail.

### API

`GET /api/v1/products/{slug}`

Response `200`:

```json
{
  "id": 1,
  "slug": "catan",
  "name": "Catan",
  "description": "Comercio y expansión en la isla de Catan.",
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
```

The response does not include `sku`, `active`, `createdAt` or `updatedAt`.

### Errors

- `404 application/problem+json` for an unknown or inactive slug.
- Problem detail fields: `type`, `title`, `status`, `detail`, `instance`.

### Security

Public endpoint; no token is required.

### Observability

No new metric is required. Existing HTTP metrics cover the endpoint.

### Tests

- `ProductControllerTest` additions:
  - Active product returns `200` with the full public shape.
  - Unknown slug returns `404`.
  - Inactive product returns `404`.
  - Response does not contain `sku`, `active` or timestamps.
- Run with `source scripts/podman-env.sh && ./mvnw test`.

## Out of scope

- Reviews, ratings or moderation.
- Related products or recommendations.
- Admin detail by numeric ID (STORY-005).
- Caching or ETag support.

## Assumptions

- Slug is immutable enough for public links in the MVP; if it changes, old links
  return `404` until redirects are added.
- Stock is informational in this story; no reservation happens.

## Open questions

None.

## Ponytail limits

- `// ponytail: no slug history or redirects, add when products are renamed in production`
- `// ponytail: no detail caching, add when catalog read latency is measured`

## Traceability

- Spec: `bgg/specs/004-product-detail/spec.md`
- Plan: `bgg/specs/004-product-detail/plan.md`
- Tasks: `bgg/specs/004-product-detail/tasks.md`
- Contract: `contracts/products.yaml` (detail subset; consolidated in STORY-006)
- Evidence: `./mvnw clean verify` green (43 tests: 3 platform, 23 controller, 17 repository); dev `GET /api/v1/products/ark-nova` returns `200` with all public fields and no `sku`, `active`, `createdAt` or `updatedAt`; unknown `does-not-exist` and case-mismatched `ARK-NOVA` return `404 application/problem+json`; `/q/openapi` lists `/api/v1/products/{slug}`; contract lint clean; inactive-slug `404` covered by automated test
