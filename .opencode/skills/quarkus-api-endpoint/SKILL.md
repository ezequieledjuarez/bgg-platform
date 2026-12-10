---
name: quarkus-api-endpoint
description: Add a REST endpoint to a bgg Quarkus service with DTO records, Jakarta Validation, RFC 7807 error mapping, OpenAPI annotations and RestAssured tests. Use when adding or changing product, auth, payment or any other HTTP API.
---

# Quarkus API Endpoint

Use this skill for new or changed REST endpoints. Create the entity and migration first with `quarkus-persistence-migration` when the endpoint persists data.

## Ponytail discipline

- Load `ponytail`. Add only the operations and DTO fields the task needs; do not
  copy every method from the template.
- Reuse existing DTOs, the shared `ProblemDetail`/mapper and the current mapping
  location. Do not add a service or repository layer unless the endpoint needs
  it.
- Start from `Resource.java` and delete the unused `list()`, `get()` or `create()`
  methods before finishing. A list endpoint is opt-in.
- Add one small RestAssured test for the new behavior. Expand only for
  validation, not-found, conflict, auth or error-mapping cases the change
  introduces.
- Keep OpenAPI annotations accurate and end with what you skipped and the risk.

## Inputs

- `{{RESOURCE}}`: PascalCase domain name, for example `Product`
- `{{RESOURCE_LOWER}}`: lowerCamel variable name, for example `product`
- `{{PATH}}`: kebab-case plural path segment, for example `products`
- `{{PACKAGE}}`: service package, for example `org.ecommerce.bgg`

## Workflow

1. Read the existing resource, DTO, mapper and test patterns before editing.
2. Create or update the entity and Flyway migration only if the endpoint persists data.
3. Add only the required request/response DTO records under `dto/`; reuse existing DTOs when they fit; never return entities from a resource.
4. Add the resource under `resource/` using `/api/{{PATH}}` as the base path. Delete unused template methods; add `list()` only when requested.
5. Mark write methods `@Transactional`; map entities to DTOs in one place.
6. Use `NotFoundException` plus the RFC 7807 mapper for missing resources; do not create a parallel error hierarchy.
7. Add the smallest RestAssured test under `src/test/java/{{PACKAGE}}/`; expand only for the behavior the change introduces.
8. Add OpenAPI annotations for summaries and response codes.
9. Run `source scripts/podman-env.sh && ./mvnw test -Dtest={{RESOURCE}}ResourceTest`.

## Templates

- `templates/CreateResourceRequest.java` -> `Create{{RESOURCE}}Request.java`
- `templates/ResourceResponse.java` -> `{{RESOURCE}}Response.java`
- `templates/Resource.java` -> `{{RESOURCE}}Resource.java`
- `templates/ProblemDetail.java`
- `templates/NotFoundException.java`
- `templates/NotFoundExceptionMapper.java`
- `templates/ResourceTest.java` -> `{{RESOURCE}}ResourceTest.java`

## Conventions

- Paths: `/api/<plural-kebab>`, for example `/api/products`.
- DTOs are Java records with Jakarta Validation annotations on request records.
- Writes are transactional; reads do not need it.
- Errors use `application/problem+json` with type/title/status/detail/instance.
- Tests use RestAssured against `@QuarkusTest`; PostgreSQL comes from Podman Dev Services.
- Keep OpenAPI accurate; Swagger UI is available at `/q/swagger-ui`.
- No service or repository layer by default; use Panache active record and add a
  layer only when the behavior does not fit.
- Delete unused template methods and imports before running the test.
