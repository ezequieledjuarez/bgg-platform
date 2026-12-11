---
name: quarkus-api-endpoint
description: Add a REST endpoint to a bgg Quarkus service with a controller, service interface/implementation, DTO records, Jakarta Validation, RFC 7807 error mapping, OpenAPI annotations and RestAssured tests. Use when adding or changing product, auth, payment or any other HTTP API.
---

# Quarkus API Endpoint

Use this skill for new or changed REST endpoints. Create the model, repository and migration first with `quarkus-persistence-migration` when the endpoint persists data.

Every domain follows `Controller -> Service -> Repository`. This skill owns the top of that chain: the controller, the service interface plus implementation, the DTOs and the mapper.

## Ponytail discipline

- Load `ponytail`. Add only the operations and DTO fields the task needs; do not
  copy every method from the template.
- Reuse existing DTOs and the shared `ProblemDetail`/mapper. Do not add extra
  layers beyond the required controller, service, repository and mapper.
- Start from `Controller.java` and delete the unused `get()` or `create()`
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

1. Read the existing controller, service, DTO, mapper and test patterns before editing.
2. Create or update the model, repository and Flyway migration first with `quarkus-persistence-migration` if the endpoint persists data.
3. Add only the required request/response DTO records under `dto/`; never return or accept models from a controller.
4. Add the service interface under `service/` using `templates/Service.java`. It exposes use cases with DTOs.
5. Add the implementation under `service/` using `templates/ServiceImpl.java`. It orchestrates the repository, mapper, transactions and not-found errors.
6. Add the mapper under `mapper/` using `templates/Mapper.java`. It is the only place that converts model and DTOs.
7. Add the controller under `controller/` using `templates/Controller.java` with `/api/{{PATH}}` as the base path. Delete unused template methods.
8. Use `NotFoundException` plus the RFC 7807 mapper for missing resources; throw it from the service implementation, not the controller.
9. Add the smallest RestAssured test under `src/test/java/{{PACKAGE}}/`; expand only for the behavior the change introduces.
10. Add OpenAPI annotations for summaries and response codes on the controller.
11. Run `source scripts/podman-env.sh && ./mvnw test -Dtest={{RESOURCE}}ControllerTest`.

## Dependency rules

- `Controller` imports only `dto` and `service`. It never imports `repository`, `model` or Panache.
- `ServiceImpl` imports `repository`, `model`, `mapper`, `dto` and `exception`.
- `RepositoryImpl` imports `model` and Panache. It never imports `dto`, `service` or `controller`.
- `@Transactional` only on write methods of `*ServiceImpl`.
- Models never leave the service or repository; controllers only see DTOs.

## Templates

- `templates/Controller.java` -> `controller/{{RESOURCE}}Controller.java`
- `templates/Service.java` -> `service/{{RESOURCE}}Service.java`
- `templates/ServiceImpl.java` -> `service/{{RESOURCE}}ServiceImpl.java`
- `templates/Mapper.java` -> `mapper/{{RESOURCE}}Mapper.java`
- `templates/CreateResourceRequest.java` -> `dto/Create{{RESOURCE}}Request.java`
- `templates/ResourceResponse.java` -> `dto/{{RESOURCE}}Response.java`
- `templates/ProblemDetail.java`
- `templates/NotFoundException.java`
- `templates/NotFoundExceptionMapper.java`
- `templates/ControllerTest.java` -> `{{RESOURCE}}ControllerTest.java`

## Conventions

- Paths: `/api/<plural-kebab>`, for example `/api/products`.
- Controllers are named `*Controller` and live in `controller/`; do not add new `*Resource` classes.
- DTOs are Java records with Jakarta Validation annotations on request records.
- Writes are transactional in the service implementation; reads do not need it.
- Errors use `application/problem+json` with type/title/status/detail/instance.
- Tests use RestAssured against `@QuarkusTest`; PostgreSQL comes from Podman Dev Services.
- Keep OpenAPI accurate; Swagger UI is available at `/q/swagger-ui`.
- Delete unused template methods and imports before running the test.
