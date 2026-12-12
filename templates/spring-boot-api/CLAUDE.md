# Project instructions

This project is built with the software factory (`kotlin-factory` plugin). Its rules load at the start of every session.

## Build

- Java 25, Maven wrapper: `./mvnw verify` runs the tests and the Konsist architecture tests. It must pass before any PR. It also installs the git hooks (`core.hooksPath=.githooks`).
- Style: the pre-commit hook runs ktlint and detekt on the Kotlin files of each commit (CLI jars fetched once into `target/lint-tools`). Fix with `./mvnw ktlint:format`. CI runs the same checks as a backstop.
- Modules, from the inside out: `domain` (pure Kotlin, no framework), `application` (use cases and ports), `infrastructure` (adapters implementing the ports), `app` (Spring Boot: controllers, configuration classes wiring the use cases as beans, `main`). `architecture-tests` enforces the layering and the coding conventions.

- HTTP: business controllers are mapped under `/api/v{n}` (`@RequestMapping(API_V1)`, see `app/.../http/ApiPaths.kt` and the rest-api-design skill); `RoutesVersioningTest` enforces it. Errors are Problem Details (`spring.mvc.problemdetails.enabled`).
- Use cases and adapters are plain Kotlin classes, declared as beans in `app/.../configuration`; no Spring annotation outside `app`.

## Workflow

1. Specify with `/mattpocock-skills:grill-me`, then `/mattpocock-skills:to-spec`.
2. Split with `/mattpocock-skills:to-tickets` (GitHub issues, vertical slices, Given-When-Then acceptance criteria).
3. Add the `agent:implement` label to one ticket: the Agent workflow implements it and opens a PR. Only a human adds this label. (`ready-for-agent`, set by the spec and ticket skills, only means the ticket is ready; it starts nothing.)
4. CI and the Review workflow check the PR. A human merges.
