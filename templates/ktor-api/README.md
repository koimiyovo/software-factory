# Ktor API template

Kotlin + Ktor REST API, Maven, Java 25, hexagonal architecture.

```bash
./mvnw verify                      # tests, ktlint, detekt, Konsist
./mvnw -pl app -am package -DskipTests && java -jar app/target/app-0.1.0-SNAPSHOT.jar
curl localhost:8080/health
```

See `CLAUDE.md` for the agent workflow and `docs/adr/` for architecture decisions.
