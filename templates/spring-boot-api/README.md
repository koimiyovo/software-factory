# Spring Boot API template

Kotlin + Spring Boot 4 REST API (Spring MVC), Maven, Java 25, Domain-Driven Design with a hexagonal architecture.

```bash
./mvnw verify                      # tests and Konsist; installs the pre-commit hook
./mvnw ktlint:check detekt:check   # style, also run by the pre-commit hook
./mvnw ktlint:format               # fix formatting
./mvnw -pl main -am package -DskipTests && java -jar main/target/main-0.1.0-SNAPSHOT.jar
curl localhost:8080/health          # technical endpoint
curl localhost:8080/api/v1/status   # business endpoints live under /api/v{n}
```

Modules: `domain` (model, primary and secondary ports) ← `application` (services) ; `infrastructure-*` (adapters, one module each) → `domain` ; `main` wires everything.

Frontend: `/angular-factory:new-frontend` adds an Angular `frontend` module (neutral, Angular Material or Tailwind), built and checked by the same `./mvnw verify`. Then `cd frontend && PATH="$PWD/node:$PATH" npm start` serves it on http://localhost:4200, with `/api` and `/health` proxied to port 8080.

See `CLAUDE.md` for the agent workflow and `docs/adr/` for architecture decisions.
