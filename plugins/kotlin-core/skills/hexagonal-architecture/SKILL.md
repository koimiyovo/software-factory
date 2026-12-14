---
name: hexagonal-architecture
description: Place new code in the right module of a factory Kotlin project (domain, application, infrastructure-*, main), name use cases, services, ports and adapters, and keep dependencies pointing the right way. Use before adding a class, a use case, a port, an adapter, an endpoint or a module.
---

# Hexagonal architecture

How to model inside `domain` is the `domain-driven-design` skill. This one is where things go.

## Modules

| Module | Holds | Depends on |
|---|---|---|
| `domain` | `model` (aggregates, entities, value objects, domain exceptions), `port.primary` (`XxxUseCase` + `XxxCommand`/`XxxQuery`), `port.secondary` (interfaces the domain needs) | nothing |
| `application` | one `XxxService` per `XxxUseCase` | `domain` |
| `infrastructure-<kind>` | adapters of one kind: `infrastructure-api` (routes or controllers, DTOs, error mapping), `infrastructure-persistence`, `infrastructure-system`, `infrastructure-notification`… | `domain` only |
| `main` | composition root: builds services and adapters, starts the server (Ktor `main` or `@SpringBootApplication` and `@Bean`s) | everything |

`domain` and `application` import no framework (no Ktor, Spring, serialization, persistence). An `infrastructure-*` module never depends on `application` or on another `infrastructure-*` module: a route reaches a use case only through its interface.

## Naming

- Primary port: `CreateTaskUseCase`, a `fun interface` with one `execute` function taking a command or query (or nothing) and returning domain types.
- Its implementation: `CreateTaskService` in `application`, the same name with `Service` instead of `UseCase`. Exactly one per use case.
- Secondary port: named by its role, no `Port` suffix: `TaskRepository`, `Clock`, `NotificationSender`.
- Adapter: technology prefix plus the port name: `PostgresTaskRepository`, `InMemoryTaskRepository`, `SystemClock`, `SmtpNotificationSender`.
- Packages: `<base>.domain.model.<aggregate>`, `<base>.domain.port.primary`, `<base>.domain.port.secondary`, `<base>.application.<aggregate>`, `<base>.infrastructure.<kind>`, `<base>.main`.

## Where does it go?

- A rule that would still be true without a database or HTTP: `domain.model`.
- "When the user does X, the system does Y": a `XxxUseCase` in `domain.port.primary` and its `XxxService` in `application`.
- The service needs the outside world (store, send, read time, call an API): a secondary port in `domain.port.secondary`, implemented by an adapter in the matching `infrastructure-*` module.
- JSON shape, HTTP status, routing: `infrastructure-api`. DTOs stay there; map them to commands and value objects at the edge and never serialize domain types directly.
- Creating an object graph, reading configuration, choosing an adapter: `main`.

## Adding an infrastructure module

1. Create `infrastructure-<kind>/pom.xml` with the parent, `<artifactId>infrastructure-<kind></artifactId>` and a single project dependency on `domain`, plus its technical libraries.
2. Add the module to the parent `<modules>` and `<dependencyManagement>`, and as a dependency of `main`.
3. Put the code in `<base>.infrastructure.<kind>` and wire the adapter in `main`.

## Rules

- Services take their ports through the constructor. No service locator, no global state, no framework annotation on services: `main` creates them and the adapters (Spring: `@Bean` methods in `main/.../configuration`). An adapter may use its framework inside its own module (Spring MVC in `infrastructure-api`, a persistence library in `infrastructure-persistence`).
- Test each module at its own level: `domain` and `application` with fakes of the ports, adapters with integration tests, routes with the framework's test host and fake use cases, `main` with one wiring test.
- `architecture-tests` (Konsist) checks the module graph and these conventions. If it fails, move or rename the code; never weaken the test. Changing the boundaries needs an ADR.
