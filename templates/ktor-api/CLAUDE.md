# Project instructions

This project is built with the software factory (`kotlin-factory` plugin). Its rules load at the start of every session.

## Build

- Java 25, Maven wrapper: `./mvnw verify` runs the tests, ktlint, detekt and the Konsist architecture tests. It must pass before any PR.
- Modules, from the inside out: `domain` (pure Kotlin, no framework), `application` (use cases and ports), `infrastructure` (adapters implementing the ports), `app` (Ktor wiring and HTTP). `architecture-tests` enforces the layering and the coding conventions.

## Workflow

1. Specify with `/mattpocock-skills:grill-me`, then `/mattpocock-skills:to-spec`.
2. Split with `/mattpocock-skills:to-tickets` (GitHub issues, vertical slices, Given-When-Then acceptance criteria).
3. Label one issue `ready-for-agent`: the Agent workflow implements it and opens a PR.
4. CI and the Review workflow check the PR. A human merges.
