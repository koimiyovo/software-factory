# Spring Boot API template

Kotlin + Spring Boot 4 REST API (Spring MVC), Maven, Java 25, hexagonal architecture.

```bash
./mvnw verify                      # tests and Konsist; installs the pre-commit hook
./mvnw ktlint:check detekt:check   # style, also run by the pre-commit hook
./mvnw ktlint:format               # fix formatting
./mvnw -pl app -am package -DskipTests && java -jar app/target/app-0.1.0-SNAPSHOT.jar
curl localhost:8080/health          # technical endpoint
curl localhost:8080/api/v1/status   # business endpoints live under /api/v{n}
```

See `CLAUDE.md` for the agent workflow and `docs/adr/` for architecture decisions.
