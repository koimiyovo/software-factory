---
name: rest-api-design
description: Design or change REST endpoints consistently (resource naming, HTTP methods and status codes, Problem Details errors, pagination, versioning, OpenAPI). Use before adding or changing any HTTP endpoint.
---

# REST API design

## Resources and methods

- Plural nouns, kebab-case, no verbs: `/accounts`, `/accounts/{accountId}/transactions`.
- `GET` reads (safe, no side effect), `POST` creates (or triggers an action on a sub-resource: `/orders/{id}/cancellation`), `PUT` replaces, `PATCH` partially updates, `DELETE` removes.
- JSON field names in camelCase. Dates and times in ISO 8601, UTC, with offset. Money as a string decimal plus currency code, never a float.

## Status codes

| Case | Code |
|---|---|
| Read OK | 200 |
| Created | 201 with a `Location` header |
| Accepted for async work | 202 |
| Success with no body | 204 |
| Malformed or invalid input | 400 |
| Not authenticated / not allowed | 401 / 403 |
| Not found | 404 |
| Conflict with current state (duplicate, version mismatch) | 409 |
| Valid syntax but business rule refused | 422 |
| Unexpected failure | 500, with no internal detail leaked |

## Errors: Problem Details (RFC 9457)

Every error body is `application/problem+json` with `type`, `title`, `status`, `detail`, `instance`. Use a stable `type` URI per business error (for example `/problems/insufficient-funds`) and add extension members for machine-readable details (`invalidFields`). Map domain errors (sealed types) to problems in the `app` layer, in one place.

## Collections

- Paginate every list that can grow: `?limit=` and `?cursor=` (or `?page=`), return the next cursor in the body.
- Filtering and sorting through query parameters: `?status=open&sort=-createdAt`.

## Versioning and contract

- Version in the path when a breaking change is unavoidable: `/v2/...`. Additive changes (new optional fields, new endpoints) are not breaking.
- Keep the OpenAPI description in sync with the code in the same PR. A route without its OpenAPI entry is not done.

## Tests

For each endpoint: the happy path, each documented error status, and the exact JSON shape (test host, Given-When-Then).
