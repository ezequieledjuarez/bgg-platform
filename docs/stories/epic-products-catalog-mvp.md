# EPIC-PRODUCTS-CATALOG-MVP — Products catalog MVP

| Field | Value |
| --- | --- |
| Epic | EPIC-PRODUCTS-CATALOG-MVP |
| Service | [bgg](../../../bgg) |
| Status | Done |
| Priority | P1 |
| Contracts | `contracts/products.yaml` v0.4.0 |
| Specs | `bgg/specs/001` through `bgg/specs/006` |

## Goal

Deliver the first complete products catalog for `bgg`: a Flyway-managed model,
public browse/search/detail, and protected admin management. The catalog becomes
the source of truth for later cart, checkout and payments features.

## Scope

- Product data with SKU, slug, description, price, stock, publisher, year,
  player counts, duration, physical box weight, language, multiple categories
  and multiple tags.
- Public catalog browsing, search, filters and detail.
- Admin create, read, update and archive.
- Keycloak/OIDC authorization with the realm role `catalog-admin`.
- OpenAPI contract, human API docs, health, metrics and contract tests.

## Non-goals

- Product images.
- Reviews, ratings or moderation.
- Category administration.
- Orders, carts, checkout, payments or stock reservations.
- Full-text ranking, fuzzy search or `pg_trgm` indexes.
- Optimistic locking or multi-writer conflict resolution.
- Hard deletion of products.

## Data model

### `product`

| Column | Type | Rules |
| --- | --- | --- |
| `id` | `BIGINT` identity | Primary key. |
| `sku` | `VARCHAR(64)` | Required, unique. |
| `slug` | `VARCHAR(160)` | Required, unique. |
| `name` | `VARCHAR(200)` | Required. |
| `description` | `TEXT` | Optional. |
| `price` | `NUMERIC(12,2)` | Required, `>= 0`. |
| `stock` | `INTEGER` | Required, `>= 0`, default `0`. |
| `publisher` | `VARCHAR(120)` | Optional. |
| `publication_year` | `INTEGER` | Optional, plausible range. |
| `min_players` | `INTEGER` | Optional, `> 0`. |
| `max_players` | `INTEGER` | Optional, `>= min_players`. |
| `playing_time_minutes` | `INTEGER` | Optional, `> 0`. |
| `weight_grams` | `INTEGER` | Physical box weight, `> 0`. |
| `language` | `VARCHAR(40)` | One value. |
| `active` | `BOOLEAN` | Required, default `true`. |
| `created_at` | `TIMESTAMPTZ` | Required, default `now()`. |
| `updated_at` | `TIMESTAMPTZ` | Required, default `now()`. |

### `product_category`

| Column | Type | Rules |
| --- | --- | --- |
| `product_id` | `BIGINT` | FK to `product`, cascade delete. |
| `category` | `VARCHAR(80)` | Required. |

Primary key `(product_id, category)`; index on `category`.

### `product_tag`

| Column | Type | Rules |
| --- | --- | --- |
| `product_id` | `BIGINT` | FK to `product`, cascade delete. |
| `tag` | `VARCHAR(60)` | Required. |

Primary key `(product_id, tag)`; index on `tag`.

The JPA model uses `@ElementCollection` for both collections, so no separate
child entities are needed.

## API

### Public

| Method | Path | Purpose |
| --- | --- | --- |
| `GET` | `/api/v1/products` | Paginated browse, search and filters. |
| `GET` | `/api/v1/products/{slug}` | Product detail for active products. |

### Admin

| Method | Path | Purpose |
| --- | --- | --- |
| `GET` | `/api/v1/admin/products` | Paginated list including inactive products. |
| `GET` | `/api/v1/admin/products/{id}` | Admin product detail. |
| `POST` | `/api/v1/admin/products` | Create a product. |
| `PUT` | `/api/v1/admin/products/{id}` | Replace product data; may reactivate. |
| `DELETE` | `/api/v1/admin/products/{id}` | Archive (`active=false`). |

## Catalog rules

- Public endpoints return only `active=true` products.
- Pagination is 0-based; `size` defaults to 20 and is limited to 100.
- Default public sort is `name`. Allowed sorts: `name`, `price_asc`,
  `price_desc`, `newest`.
- `q` matches name or publisher case-insensitively with a contains match.
- `category` and `tag` filters accept one value each in the MVP; a product may
  have many categories and tags.
- `language` is an exact match.
- `minPrice` and `maxPrice` are inclusive; `players` must fall between
  `min_players` and `max_players`; `year` is an exact match.
- An empty result is `200` with an empty page, not `404`.
- Invalid values, inverted ranges and unknown sorts return `400`.

## Authorization

```text
User -> Keycloak -> JWT with realm role "catalog-admin"
     -> bgg OIDC resource server -> @RolesAllowed("catalog-admin")
     -> 200 or 403
```

- Keycloak is the identity provider; `bgg` does not store an admin flag.
- Public endpoints do not require a token.
- Admin endpoints require a bearer token with `catalog-admin`.
- Missing or invalid token returns `401`; a valid token without the role
  returns `403`.
- Tests use `@TestSecurity`; OIDC is disabled only in the `test` profile.
- A versioned local realm lives in `keycloak/realm-bgg.json` and is mounted by
  `compose.yaml` for development only.

## Stories

| Story | Title | Priority | Depends on |
| --- | --- | --- | --- |
| [STORY-001](001-catalog-persistence.md) | Catalog persistence and service baseline | P1 | none |
| [STORY-002](002-catalog-browse.md) | Public catalog browse | P1 | STORY-001 |
| [STORY-003](003-catalog-search-filter.md) | Catalog search and filters | P1 | STORY-001, STORY-002 |
| [STORY-004](004-product-detail.md) | Product detail | P1 | STORY-001 |
| [STORY-005](005-admin-product-management.md) | Admin product management | P2 | STORY-001 |
| [STORY-006](006-products-contracts-observability.md) | Contracts, docs and observability consolidation | P2 | STORY-001 to STORY-005 |

## Delivery order

1. STORY-001 establishes the schema, model, repository and platform endpoints.
2. STORY-002 and STORY-004 deliver the first public read paths.
3. STORY-003 adds discovery on top of the read path.
4. STORY-005 adds protected writes and local Keycloak setup.
5. STORY-006 consolidates the contract, docs and evidence.

## Decisions

- One PostgreSQL database per service; Flyway owns the schema (ADR 0004).
- Prices are expressed in ARS; the MVP has no currency column.
- Product language is free text (max 40), not a closed enum.
- SKU and slug are caller-provided by admins; the service does not generate them.
- Categories and tags are free text, case-sensitive as stored.
- Physical weight is stored as an integer number of grams.
- Categories are multi-valued; language is single-valued.
- Stock is edited through admin product create/update; no reservations yet.
- Archive is a soft delete; reactivation uses `PUT` with `active=true`.
- Admin identity is a Keycloak realm role, not a local column.

## Risks and limits

- Search uses simple case-insensitive matching; leading-wildcard queries may
  scan at high volume. Add `pg_trgm` only after measurement.
- No optimistic locking; concurrent admin edits are last-write-wins.
- No hard delete or audit trail for admin changes.
- Keycloak realm import is development-only and must not hold production
  credentials.

## Ponytail limits

- `-- ponytail: no pg_trgm or full-text ranking, add when measured search latency or relevance requires it`
- `-- ponytail: no optimistic locking, add when concurrent admin edits become real`
- `-- ponytail: no stock reservations, add with orders and checkout`
- `# ponytail: dev-only Keycloak realm, replace with managed production configuration`
