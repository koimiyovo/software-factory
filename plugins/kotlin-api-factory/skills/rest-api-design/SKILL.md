---
name: rest-api-design
description: Design or change REST endpoints consistently (resource naming, HTTP methods and status codes, Problem Details errors, pagination, versioning, OpenAPI). Use before adding or changing any HTTP endpoint.
---

# REST API design

## Resources and methods

- Plural nouns, kebab-case, no verbs: `/api/v1/accounts`, `/api/v1/accounts/{accountId}/transactions`.
- `GET` reads (safe, no side effect), `POST` creates (or triggers an action on a sub-resource: `/orders/{id}/cancellation`), `PUT` replaces, `PATCH` partially updates, `DELETE` removes.
- JSON field names in camelCase. Dates and times in ISO 8601, UTC, with offset. Money as a string decimal plus currency code, never a float.

## Status codes

| Case | Code |
|---|---|
| Read OK | 200 |
| Created | 201 with a `Location` header |
| Accepted for async work | 202 |
| Success with no body | 204 |
| Malformed or invalid input (`InvalidValueException`) | 400 |
| Not authenticated / not allowed | 401 / 403 |
| Not found (`NotFoundException`) | 404 |
| Conflict with current state or a business rule refused (`ConflictException`) | 409 |
| Unexpected failure | 500, with no internal detail leaked |

## Errors: Problem Details (RFC 9457)

Every error body is `application/problem+json` with `type`, `title`, `status`, `detail`, `instance`. Use a stable `type` URI per business error (for example `/problems/insufficient-funds`) and add extension members for machine-readable details (`invalidFields`). Domain exceptions become problems in one place in `infrastructure-api` (`ProblemDetails.kt` in Ktor, `DomainExceptionHandler` in Spring); a new error category needs an ADR.

## Collections

- Paginate every list that can grow: `?limit=` and `?cursor=` (or `?page=`), return the next cursor in the body.
- Filtering and sorting through query parameters: `?status=open&sort=-createdAt`.

## Versioning and contract

- Every business endpoint lives under a versioned prefix `/api/v{n}/...` (`/api/v1/accounts`). Only technical endpoints (`/health`) sit outside it. In the Ktor template, add routes inside `route(apiVersion(n))` in `infrastructure-api/.../ApiRoutes.kt`; in the Spring Boot template, map controllers with `@RequestMapping(API_V1)`. `RoutesVersioningTest` fails the build otherwise.
- Additive changes (new optional fields, new endpoints) stay in the current version. A breaking change opens the next version (`/api/v2/...`) next to the previous one, which keeps working until its clients have moved. Record the new version and the retirement plan of the old one in an ADR.
- The contract is **spec-first**: `infrastructure-api/src/main/resources/openapi.yaml` (OpenAPI 3.1) is the source of truth for the backend and for the frontend, which generates its types from it. Write or change the operation and its schemas there first, in the same PR as the route, then the route test, then the route.
- `OpenApiCoverageTest` fails when the routes and `openapi.yaml` do not list the same operations (method + path).
- Every route test checks its response against the contract with `OpenApiContract().assertResponseConforms(method, path, status, contentType, body)`: status, media type and body schema. Schemas use `additionalProperties: false` so an undocumented field fails too.

## Tests

For each endpoint: the happy path, each documented error status, and the exact JSON shape (test host, Given-When-Then), each response checked with `OpenApiContract`.
