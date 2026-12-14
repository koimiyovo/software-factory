# Project instructions

This project is built with the software factory (`factory-core`, `kotlin-core` and `kotlin-api-factory` plugins). Their rules load at the start of every session.

## Build

- Java 25, Maven wrapper: `./mvnw verify` runs the tests and the Konsist architecture tests. It must pass before any PR. It also installs the git hooks (`core.hooksPath=.githooks`).
- Style: the pre-commit hook runs ktlint and detekt on the Kotlin files of each commit (CLI jars fetched once into `target/lint-tools`). Fix with `./mvnw ktlint:format`. CI runs the same checks as a backstop.
- Commits: the message starts with `[<branch>] ` (`[feature/42-create-ticket] Reject a blank title`). The `prepare-commit-msg` hook adds it, the `commit-msg` hook checks it, and CI checks every commit of a PR.
- Modules (Domain-Driven Design, hexagonal; see the `hexagonal-architecture` and `domain-driven-design` skills and `docs/adr/`):
  - `domain`: pure Kotlin. `model` (aggregates, entities, value objects, domain exceptions), `port.primary` (`XxxUseCase` interfaces with their `Command`/`Query`), `port.secondary` (interfaces the domain needs, named by role: `TaskRepository`, `Clock`).
  - `application`: one `XxxService` per `XxxUseCase` (`CreateTaskUseCase` → `CreateTaskService`). Plain Kotlin, no Spring annotation.
  - `infrastructure-*`: one module per kind of adapter, depending only on `domain`: `infrastructure-api` (Spring MVC controllers, DTOs, `DomainExceptionHandler`), `infrastructure-system` (process-level adapters), and new ones as needed (`infrastructure-persistence`, `infrastructure-notification`…).
  - `main`: the only module that sees everything: `@SpringBootApplication`, `application.yml`, and `configuration/` classes declaring services and adapters as `@Bean`s.
  - `architecture-tests`: Konsist checks of the layering, the DDD conventions and the coding conventions.
- Values: no primitive (`String`, `Int`, `UUID`, `Instant`…) in entities, commands, queries or port signatures; wrap them in `@JvmInline value class` value objects that validate in `init`.
- HTTP: business controllers are mapped under `/api/v{n}` (`@RequestMapping(API_V1)`, see `infrastructure-api/.../ApiPaths.kt` and the rest-api-design skill); `RoutesVersioningTest` enforces it. The contract is spec-first in `infrastructure-api/src/main/resources/openapi.yaml`: `OpenApiCoverageTest` compares it with the routes, and route tests check responses with `OpenApiContract`. Errors are Problem Details: domain exceptions (`InvalidValueException`, `NotFoundException`, `ConflictException`) become 400/404/409 in `DomainExceptionHandler`.
- Controller tests in `infrastructure-api` start a test context (`ApiTestApplication`) with fake use cases; `main` tests the real wiring.
- Frontend, once `/angular-factory:new-frontend` has added `frontend/`: an Angular module built by `./mvnw verify` (ESLint with the factory rules, Knip, Vitest tests, build) with the Node that Maven downloads into `frontend/node`. Features follow the `angular-hexagonal` skill; API types are generated from `openapi.yaml` into `src/generated/api` (never edited, never committed). The pre-commit hook runs ESLint and Prettier on staged frontend files.

## Workflow

1. Specify with `/mattpocock-skills:grill-me`, then `/mattpocock-skills:to-spec`.
2. Split with `/mattpocock-skills:to-tickets` (GitHub issues, vertical slices, Given-When-Then acceptance criteria).
3. Add the `agent:implement` label to one ticket: the Agent workflow implements it and opens a PR. Only a human adds this label. (`ready-for-agent`, set by the spec and ticket skills, only means the ticket is ready; it starts nothing.)
4. CI and the Review workflow check the PR. A human merges.
