# 1. Domain-Driven Design in hexagonal Gradle modules

Status: accepted

## Context

Agents and humans both change this code. The boundaries between business rules, use cases, adapters and wiring must be obvious and checked by a machine, not only by review. The business vocabulary must show in the code. Android code tends to mix all of it in the app module.

## Decision

- `domain` holds the model (aggregates, entities, value objects, domain exceptions) and the ports: primary ports are `XxxUseCase` interfaces with a single `execute` function, secondary ports are interfaces named by their role (`ProductRepository`). It is a plain Kotlin module; only `kotlinx.coroutines` is allowed, for `suspend` functions and `Flow` in ports.
- `application` implements each `XxxUseCase` in an `XxxService`. It depends only on `domain` and imports no framework.
- Adapters live in `infrastructure-*` modules, one per kind (`infrastructure-ui`, `infrastructure-system`, `infrastructure-persistence`…). Each depends only on `domain`, never on `application` or another adapter module, so a ViewModel can only reach a use case through its interface.
- `main` is the Android application module and the composition root: the only module that depends on everything. Hilt provides services and adapters from `@Provides` functions there, so services carry no annotation. Hilt annotations are also allowed in `infrastructure-ui` (`@HiltViewModel`) and `infrastructure-system` (`@HiltWorker`).
- Primitive values are wrapped in value objects (`@JvmInline value class`) that validate on construction. Business errors are subclasses of `InvalidValueException`, `NotFoundException` or `ConflictException`, turned into UI state by the ViewModel.
- Gradle dependencies enforce the module graph at compile time; the `architecture-tests` module checks the rest with Konsist on every `./gradlew check`.

## Consequences

A dependency pointing the wrong way does not compile or fails `./gradlew check`. Adding a framework to `domain` or `application` needs a new ADR. Small features cost a few more files (command, use case, service, value objects, UI state); that is the price of explicit boundaries. The factory builds with Gradle here, unlike its Maven backends, because the Android Gradle plugin exists only for Gradle.
