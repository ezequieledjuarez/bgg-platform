# STORY-003 — Catalog search and filters

| Field | Value |
| --- | --- |
| ID | STORY-003 |
| Epic | [EPIC-PRODUCTS-CATALOG-MVP](epic-products-catalog-mvp.md) |
| Service | `bgg` |
| Priority | P1 |
| Status | Done |
| Depends on | [STORY-001](001-catalog-persistence.md), [STORY-002](002-catalog-browse.md) |
| Contract | `contracts/products.yaml` (search/filter subset; consolidated in STORY-006) |
| Spec | `bgg/specs/003-catalog-search-filter/spec.md` |
| Plan | `bgg/specs/003-catalog-search-filter/plan.md` |
| Tasks | `bgg/specs/003-catalog-search-filter/tasks.md` |

## Context

Browsing the full catalog is not enough once it grows. Visitors need to search by
name or publisher and narrow results by category, tag, language, price, player
count and publication year.

## User story

As a visitor, I want to search and filter the catalog so that I can find games
that match what I am looking for.

## Business rules

- Search and filters apply only to `active=true` products.
- `q` matches `name` or `publisher` case-insensitively with a contains match.
- `category` and `tag` accept one value each in the MVP. A product matches when
  it contains that category or tag.
- `language` is an exact match.
- `minPrice` and `maxPrice` are inclusive; both are optional and
  `minPrice <= maxPrice`.
- `players` matches products where `min_players <= players <= max_players`.
- `year` is an exact publication-year match.
- Filters combine with AND semantics.
- Pagination and sort rules from STORY-002 apply.
- Invalid numbers, inverted ranges or unsupported values return `400`.
- No fuzzy matching, ranking or multi-category/multi-tag filters in the MVP.

## Acceptance criteria

### AC-001 — Search by name or publisher

**Given** products named "Catan" and "Azul" by publishers "Kosmos" and "Next
Move Games",
**When** a visitor searches `q=catan`,
**Then** only products whose name or publisher contains "catan"
case-insensitively are returned.

### AC-002 — Category filter

**Given** products with different categories,
**When** a visitor filters by `category=estrategia`,
**Then** only products that contain that category are returned.

### AC-003 — Tag filter

**Given** products with different tags,
**When** a visitor filters by `tag=clasico`,
**Then** only products that contain that tag are returned.

### AC-004 — Language and year

**Given** products in different languages and years,
**When** a visitor filters by `language=es` and `year=1995`,
**Then** only products matching both values are returned.

### AC-005 — Price range

**Given** products with different prices,
**When** a visitor requests `minPrice=20&maxPrice=40`,
**Then** only products with an inclusive price in that range are returned.

**Given** `minPrice` greater than `maxPrice`,
**When** the visitor submits the request,
**Then** the response is `400` problem details.

### AC-006 — Player count

**Given** products with different player ranges,
**When** a visitor requests `players=4`,
**Then** only products where `minPlayers <= 4 <= maxPlayers` are returned.

### AC-007 — Combined filters and pagination

**Given** a request with several valid filters,
**When** the visitor requests a page,
**Then** all filters are combined with AND and pagination metadata reflects the
filtered set.

### AC-008 — Invalid input

**Given** a non-numeric price, an invalid player count or an unsupported value,
**When** the visitor submits the request,
**Then** the response is `400` problem details and no product data is returned.

### AC-009 — Empty filtered result

**Given** no active product matches the filters,
**When** the visitor submits the request,
**Then** the response is `200` with an empty `content` array.

## Technical notes

### Architecture and packages

- Extend `ProductController` with query parameters.
- Extend `ProductService` and `ProductServiceImpl`.
- Add `repository/ProductFilter` as an internal query record.
- Extend `ProductRepository.findActivePage(ProductFilter, int, int, String)`.
- Reuse `ProductSummaryResponse`, `PageResponse<T>` and `ProductMapper`.

### Dependencies

No new dependency. Use the existing REST, validation and Panache extensions.

### Database and Flyway

No schema change. Use the indexes from STORY-001:

- `lower(name)` and `publisher` for search.
- `category` and `tag` for collection filters.
- `language`, `publication_year`, `price` and `active` for filters.

Do not add `pg_trgm` or full-text indexes in this story.

### Models and repositories

`ProductFilter` fields:

- `String q`
- `String category`
- `String tag`
- `String language`
- `BigDecimal minPrice`
- `BigDecimal maxPrice`
- `Integer players`
- `Integer year`

Repository query:

- Start from `active = true`.
- `q`: `(lower(name) like :q or lower(publisher) like :q)` with
  `%term%`.
- `category`: join `categories` and match the value.
- `tag`: join `tags` and match the value.
- `language`: equality.
- `minPrice` / `maxPrice`: inclusive bounds.
- `players`: `minPlayers <= :players and maxPlayers >= :players`.
- `year`: equality on `publicationYear`.
- Use `select distinct` or `count(distinct)` when joining collections.
- Apply the sort mapping from STORY-002.
- Normalize blank `q`, `category`, `tag` and `language` to absent values.

### API

`GET /api/v1/products`

Additional query parameters:

| Name | Type | Rules |
| --- | --- | --- |
| `q` | string | Trimmed; blank is ignored; max 200 characters. |
| `category` | string | Exact category; one value. |
| `tag` | string | Exact tag; one value. |
| `language` | string | Exact language. |
| `minPrice` | decimal | `>= 0`; inclusive. |
| `maxPrice` | decimal | `>= 0`; inclusive; `>= minPrice`. |
| `players` | integer | `> 0`; matches the product range. |
| `year` | integer | Plausible publication year. |

Pagination and sort parameters remain as in STORY-002.

### Errors

- `400 application/problem+json` for invalid numeric values, inverted ranges,
  invalid player counts, invalid years or unknown sort values.
- Include the offending field in the problem detail `errors` array.
- No `404` for an empty filtered result.

### Security

Public endpoint; no token is required.

### Observability

No new metric is required. Existing HTTP metrics cover the endpoint.

### Tests

- `ProductControllerTest` additions:
  - Search by name and publisher, case-insensitive.
  - Category, tag, language and year filters.
  - Inclusive price range and inverted range rejection.
  - Player-count range match.
  - Combined filters with pagination.
  - Invalid numeric values return `400`.
  - Empty filtered result returns `200` with empty `content`.
- `ProductRepositoryTest` additions:
  - Repository query returns the expected IDs for each filter.
  - `count(distinct)` is consistent with joined collection filters.
- Run with `source scripts/podman-env.sh && ./mvnw test`.

## Out of scope

- Multiple categories or tags in one request.
- Duration or weight range filters.
- Fuzzy matching, relevance ranking or typo tolerance.
- Full-text indexes or `pg_trgm`.
- Saved searches or search history.

## Assumptions

- `q` is a simple contains match, not a tokenized full-text search.
- `players` means one player count that must fall inside the product range.
- `year` is an exact match in the MVP.

## Open questions

None.

## Ponytail limits

- `-- ponytail: no pg_trgm or full-text search, add when measured latency or relevance requires it`
- `-- ponytail: one category and one tag per request, add repeated filters when discovery needs them`
- `-- ponytail: no duration or weight filters, add when users ask for them`

## Traceability

- Spec: `bgg/specs/003-catalog-search-filter/spec.md`
- Plan: `bgg/specs/003-catalog-search-filter/plan.md`
- Tasks: `bgg/specs/003-catalog-search-filter/tasks.md`
- Contract: `contracts/products.yaml` (search/filter subset; consolidated in STORY-006)
- Evidence: `./mvnw clean test` green (38 tests: 16 repository, 19 controller, 3 platform endpoints); `./mvnw verify` green; dev with 49 products: `q=catan` matches publisher "Catan Studio / Devir", `q=maldito` returns 18, `category=Juegos de Estrategia` 42, `language=es&year=2019` 19, `minPrice=65000&maxPrice=70000` 2 including 65000, `players=4` 47, combined filters page 0/1 report totals 17/4; invalid `minPrice`, inverted range, `players=0` and `year=3000` return `400 application/problem+json` with field errors; no match returns `200` with empty content; `/q/openapi` lists all 11 query parameters; contract lint clean
