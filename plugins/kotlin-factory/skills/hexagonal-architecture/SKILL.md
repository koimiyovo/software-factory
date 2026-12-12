---
name: hexagonal-architecture
description: Place new code in the right layer of a hexagonal Kotlin project (domain, application, infrastructure, app) and keep dependencies pointing inward. Use before adding a class, a use case, a port, an adapter or an endpoint.
---

# Hexagonal architecture

## Layers, from the inside out

| Layer | Holds | May depend on |
|---|---|---|
| `domain` | Entities, value objects, domain errors (sealed types), pure business rules | Nothing but the Kotlin stdlib |
| `application` | Use cases (one class, one public `execute`), ports (interfaces the use cases need) | `domain` |
| `infrastructure` | Adapters implementing the ports: persistence, HTTP clients, clocks, files | `application`, `domain` |
| `app` | Framework wiring: Ktor routes or Spring controllers, DTOs, serialization, dependency assembly (Spring `@Configuration` beans), `main` | everything |

## Where does it go?

- A rule that would still be true without a database or HTTP: `domain`.
- "When the user does X, the system does Y": a use case in `application`.
- The use case needs something from the outside world (store, send, read time, call an API): declare a **port** interface in `application`, implement it in `infrastructure`.
- JSON shape, HTTP status, routing, validation of raw input: `app`. Map DTOs to domain types at the edge; never expose domain types as JSON directly.

## Rules

- Dependencies point inward only. The domain imports no framework, not even `kotlinx.serialization`.
- Use cases take their ports through the constructor. No service locator, no global state. With Spring, use cases and adapters stay plain classes without annotations; `app` declares them as `@Bean`s.
- Test each layer at its own level: domain and use cases with fakes of the ports (no mocks of the domain), adapters with integration tests, routes with the framework's test host.
- The `architecture-tests` module (Konsist) checks the layering. If it fails, move the code; never weaken the test. A real need to change the boundaries needs an ADR (see `mattpocock-skills:domain-modeling`).
