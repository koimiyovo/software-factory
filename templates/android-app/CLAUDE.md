# Project instructions

This project is built with the software factory (`factory-core`, `kotlin-core` and `android-factory` plugins). Their rules load at the start of every session.

## Build

- Java 25, Gradle wrapper: `./gradlew check` runs the unit tests (JVM and Robolectric), the Konsist architecture tests and Android Lint (warnings are errors). It must pass before any PR. It also installs the git hooks (`core.hooksPath=.githooks`).
- Style: the pre-commit hook runs ktlint (with the Compose rules) and detekt on the Kotlin files of each commit (jars fetched once into `build/lint-tools`). Fix with `./gradlew ktlintFormat`. CI runs `./gradlew ktlintCheck detektCheck` as a backstop.
- Commits: the message starts with `[<branch>] ` (`[feature/42-add-product] Reject a blank name`). The `prepare-commit-msg` hook adds it, the `commit-msg` hook checks it, and CI checks every commit of a PR.
- Modules (Domain-Driven Design, hexagonal; see the `hexagonal-architecture`, `domain-driven-design` and `android-architecture` skills and `docs/adr/`):
  - `domain`: pure Kotlin (only `kotlinx.coroutines` is allowed, for `suspend` and `Flow` in ports). `model` (aggregates, entities, value objects, domain exceptions), `port.primary` (`XxxUseCase` interfaces with their `Command`/`Query`), `port.secondary` (interfaces the domain needs, named by role: `ProductRepository`, `Clock`).
  - `application`: one `XxxService` per `XxxUseCase` (`AddProductUseCase` → `AddProductService`). Plain Kotlin, no framework, no annotation.
  - `infrastructure-*`: one module per kind of adapter, depending only on `domain`: `infrastructure-ui` (Compose screens, ViewModels, theme, UI strings), `infrastructure-system` (Android system services: app identity, clock, WorkManager workers and schedulers), and new ones as needed (`infrastructure-persistence` with Room…).
  - `main`: the Android application module, the only one that sees everything: `Application` class, `MainActivity`, manifest, Hilt modules (`@Provides` for every service and adapter).
  - `architecture-tests`: Konsist checks of the layering, the DDD conventions, the coding conventions and where Hilt may be used (`main`, `infrastructure-ui`, `infrastructure-system`).
- Values: no primitive (`String`, `Int`, `UUID`, `Instant`, `LocalDate`…) in entities, commands, queries or port signatures; wrap them in `@JvmInline value class` value objects that validate in `init`.
- UI: one `XxxUiState` (immutable data class) per screen, exposed by the `XxxViewModel` as a `StateFlow`; `XxxRoute` collects it and calls the stateless `XxxScreen`, which has a private `@Preview`. Every user-visible text is a string resource. Composables take `modifier: Modifier = Modifier`, the only default parameter allowed.

## Run

`/android-factory:run-on-emulator` installs the debug build on an emulator and drives it (`./gradlew :main:installDebug`).

## Workflow

1. Specify with `/mattpocock-skills:grill-me`, then `/mattpocock-skills:to-spec`.
2. Split with `/mattpocock-skills:to-tickets` (GitHub issues, vertical slices, Given-When-Then acceptance criteria).
3. Add the `agent:implement` label to one ticket: the Agent workflow implements it and opens a PR. Only a human adds this label. (`ready-for-agent`, set by the spec and ticket skills, only means the ticket is ready; it starts nothing.)
4. CI and the Review workflow check the PR. A human merges.
