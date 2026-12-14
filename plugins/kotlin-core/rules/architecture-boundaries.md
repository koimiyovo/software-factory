# Architecture boundaries

Projects follow Domain-Driven Design in hexagonal modules: `domain` (model, primary and secondary ports) ← `application` (one `XxxService` per `XxxUseCase`); `infrastructure-*` adapter modules depend on `domain` only; `main` wires everything. `domain` and `application` import no framework. Primitive values live only inside value objects. See the `hexagonal-architecture` and `domain-driven-design` skills. The build and Konsist enforce this: never weaken or delete an architecture test to make a build pass.
