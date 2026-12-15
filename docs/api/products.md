# Products API

Human-readable guide for the `bgg` products service. The authoritative contract
is [`contracts/products.yaml`](../../contracts/products.yaml); if this guide and
the contract disagree, the contract wins.

## Base URL

The service listens on `http://localhost:8080` in local development. Production
URLs are supplied by the deployment environment. All paths below are relative to
the service origin.

All request and response bodies are JSON unless noted otherwise. Errors use
`application/problem+json`.

## Authentication

Public catalogue reads require no authentication:

- `GET /api/v1/products`
- `GET /api/v1/products/{slug}`

Admin operations require a bearer JWT issued by Keycloak and the realm role
`catalog-admin`:

- `GET /api/v1/admin/products`
- `GET /api/v1/admin/products/{id}`
- `POST /api/v1/admin/products`
- `PUT /api/v1/admin/products/{id}`
- `DELETE /api/v1/admin/products/{id}`

Send the token as:

```http
Authorization: Bearer <access-token>
```

Local Keycloak uses realm `bgg`, public client `bgg`, role `catalog-admin` and the
development user `catalog-admin` / `catalog-admin`:

```bash
TOKEN=$(curl -s -X POST http://localhost:8180/realms/bgg/protocol/openid-connect/token \
  -d client_id=bgg \
  -d username=catalog-admin \
  -d password=catalog-admin \
  -d grant_type=password | python3 -c 'import json,sys; print(json.load(sys.stdin)["access_token"])')
```

Missing or invalid credentials return `401`. A valid token without the
`catalog-admin` role returns `403`. Both use the problem detail format.

## Pagination

List operations accept:

| Parameter | Type | Default | Rules |
| --- | --- | --- | --- |
| `page` | integer | `0` | Zero-based; must be `>= 0`. |
| `size` | integer | `20` | Between `1` and `100`. |
| `sort` | string | `name` | One of `name`, `price_asc`, `price_desc`, `newest`. |

Every list response has the same envelope:

```json
{
  "content": [],
  "page": 0,
  "size": 20,
  "totalElements": 0,
  "totalPages": 0
}
```

## Public operations

### Browse active products

`GET /api/v1/products`

Returns active products only. Inactive products are hidden.

| Parameter | Type | Rules |
| --- | --- | --- |
| `q` | string | Case-insensitive contains match on name or publisher. Trimmed; blank is ignored. Max 200. |
| `category` | string | Exact category the product must contain. Max 80. |
| `tag` | string | Exact tag the product must contain. Max 60. |
| `language` | string | Exact language. Max 40. |
| `minPrice` | number | Inclusive minimum price in ARS; `>= 0`. |
| `maxPrice` | number | Inclusive maximum price in ARS; `>= 0` and not below `minPrice`. |
| `players` | integer | Player count that must fall inside the product's range; `>= 1`. |
| `year` | integer | Exact publication year; `>= 1000` and no later than the next calendar year. |

Filters combine with AND. `page`, `size` and `sort` are described above.

Responses:

- `200` — `ProductSummaryPage`, a page of active products.
- `400` — invalid pagination, sort or filter value.

### Get an active product by slug

`GET /api/v1/products/{slug}`

| Parameter | Type | Rules |
| --- | --- | --- |
| `slug` | path string | Public slug, max 160. Case-sensitive. |

Responses:

- `200` — `ProductDetail`.
- `404` — unknown or inactive slug. Both cases return the same not-found problem.

## Admin operations

Admin operations include active and inactive products and require the
`catalog-admin` role.

### List products

`GET /api/v1/admin/products`

Supports `page`, `size` and `sort` from the pagination section. It has no search
or filter parameters.

Responses:

- `200` — `ProductAdminPage`, including inactive products.
- `400` — invalid pagination or sort value.
- `401` — missing or invalid bearer token.
- `403` — authenticated without `catalog-admin`.

### Get a product

`GET /api/v1/admin/products/{id}`

| Parameter | Type | Rules |
| --- | --- | --- |
| `id` | path integer | Product identifier. |

Responses:

- `200` — `ProductAdmin`.
- `401`, `403` — authentication or role failure.
- `404` — unknown identifier.

### Create a product

`POST /api/v1/admin/products`

Request body: `ProductCreateRequest`.

| Field | Type | Required | Rules |
| --- | --- | --- | --- |
| `sku` | string | yes | Unique, case-sensitive. Pattern `^[A-Za-z0-9][A-Za-z0-9_-]{0,63}$`. |
| `slug` | string | yes | Unique, case-sensitive. Pattern `^[a-z0-9]+(?:-[a-z0-9]+)*$`, max 160. |
| `name` | string | yes | Max 200. |
| `description` | string or null | no | Max 10000. |
| `price` | number | yes | ARS amount, `>= 0`, at most two decimals. |
| `stock` | integer | yes | `>= 0`. Informational; no reservations. |
| `publisher` | string or null | no | Max 120. |
| `publicationYear` | integer or null | no | `>= 1000` and no later than the next calendar year. |
| `minPlayers` | integer or null | no | `>= 1`; must not exceed `maxPlayers` when both are present. |
| `maxPlayers` | integer or null | no | `>= 1`; must not be below `minPlayers` when both are present. |
| `playingTimeMinutes` | integer or null | no | `>= 1`. |
| `weightGrams` | integer | yes | `>= 1`. |
| `language` | string or null | no | Free text, max 40. |
| `categories` | array of strings or null | no | Unique values, each max 80. Trimmed; case-sensitive. |
| `tags` | array of strings or null | no | Unique values, each max 60. Trimmed; case-sensitive. |
| `active` | boolean | no | Defaults to `true`. |

Responses:

- `201` — `ProductAdmin` for the created product.
- `400` — validation failure or malformed body.
- `401`, `403` — authentication or role failure.
- `409` — SKU or slug already exists.

### Replace a product

`PUT /api/v1/admin/products/{id}`

Replaces the full representation. The body is `ProductUpdateRequest`: the same
fields and rules as `ProductCreateRequest`, with `active` required.

Responses:

- `200` — `ProductAdmin` for the updated product.
- `400` — validation failure or malformed body.
- `401`, `403` — authentication or role failure.
- `404` — unknown identifier.
- `409` — SKU or slug already belongs to another product.

### Archive a product

`DELETE /api/v1/admin/products/{id}`

Soft-deletes the product by setting `active` to `false`. Nothing is hard-deleted.
The operation is idempotent: archiving an already inactive product still returns
`204`.

Responses:

- `204` — the product is archived.
- `401`, `403` — authentication or role failure.
- `404` — unknown identifier.

Reactivation uses `PUT /api/v1/admin/products/{id}` with `"active": true`.

## Schemas

### `ProductSummary`

Public summary returned by browse.

| Field | Type | Notes |
| --- | --- | --- |
| `id` | integer | Product identifier. |
| `slug` | string | Public slug. |
| `name` | string | Product name. |
| `price` | number | ARS amount. |
| `stock` | integer | Informational units in stock. |
| `publisher` | string or null | Publisher. |
| `publicationYear` | integer or null | Publication year. |
| `minPlayers` | integer or null | Minimum players. |
| `maxPlayers` | integer or null | Maximum players. |
| `playingTimeMinutes` | integer or null | Playing time. |
| `weightGrams` | integer | Weight. |
| `language` | string or null | Language. |
| `categories` | array of strings | Categories. |
| `tags` | array of strings | Tags. |

### `ProductDetail`

`ProductSummary` plus:

| Field | Type | Notes |
| --- | --- | --- |
| `description` | string or null | Full description. |

### `ProductAdmin`

Full admin representation, returned by admin detail, create and update.

| Field | Type | Notes |
| --- | --- | --- |
| `id` | integer | Product identifier. |
| `sku` | string | Internal stock-keeping unit. |
| `slug` | string | Public slug. |
| `name` | string | Product name. |
| `description` | string or null | Full description. |
| `price` | number | ARS amount. |
| `stock` | integer | Informational units in stock. |
| `publisher` | string or null | Publisher. |
| `publicationYear` | integer or null | Publication year. |
| `minPlayers` | integer or null | Minimum players. |
| `maxPlayers` | integer or null | Maximum players. |
| `playingTimeMinutes` | integer or null | Playing time. |
| `weightGrams` | integer | Weight. |
| `language` | string or null | Language. |
| `categories` | array of strings | Categories. |
| `tags` | array of strings | Tags. |
| `active` | boolean | `false` means archived. |
| `createdAt` | date-time | Creation timestamp. |
| `updatedAt` | date-time | Last update timestamp. |

## Errors

All errors use `application/problem+json`:

```json
{
  "type": "about:blank",
  "title": "Bad Request",
  "status": 400,
  "detail": "Request validation failed.",
  "instance": "http://localhost:8080/api/v1/admin/products",
  "errors": [
    { "field": "price", "message": "must be greater than or equal to 0" }
  ]
}
```

`type`, `title` and `status` are always present. `detail`, `instance` and
`errors` appear when relevant. Validation and malformed-body errors use `400`;
duplicate SKU or slug uses `409`.

Common status codes:

| Status | Meaning |
| --- | --- |
| `400` | Invalid query parameter, validation failure or malformed JSON body. |
| `401` | Missing or invalid bearer token. |
| `403` | Authenticated caller without the `catalog-admin` role. |
| `404` | Unknown product, or an inactive or unknown public slug. |
| `409` | SKU or slug conflict. |

## Observability

Quarkus management endpoints:

| Endpoint | Purpose |
| --- | --- |
| `/q/health` | Liveness and readiness. |
| `/q/metrics` | Micrometer metrics, including HTTP metrics. |
| `/q/openapi` | OpenAPI document. Returns YAML by default; send `Accept: application/json` for JSON. |
| `/q/swagger-ui` | Swagger UI for the runtime OpenAPI document. |

## Contract and source

- Contract: [`contracts/products.yaml`](../../contracts/products.yaml)
- Service: `bgg`
- API version: `/api/v1`
