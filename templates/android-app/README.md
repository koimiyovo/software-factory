# Android app template

Kotlin + Jetpack Compose Android app, Gradle, Java 25, Domain-Driven Design with a hexagonal architecture, Hilt.

```bash
./gradlew check                        # unit tests, Robolectric, Konsist, Android Lint; installs the git hooks
./gradlew ktlintCheck detektCheck      # style, also run by the pre-commit hook
./gradlew ktlintFormat                 # fix formatting
./gradlew :main:installDebug           # install on a running emulator or device
```

Modules: `domain` (model, primary and secondary ports) ← `application` (services) ; `infrastructure-*` (adapters: `infrastructure-ui`, `infrastructure-system`) → `domain` ; `main` (Android application, Hilt modules) wires everything.

Needs the Android SDK (`ANDROID_HOME`, or `sdk.dir` in `local.properties`, which Android Studio writes).

See `CLAUDE.md` for the agent workflow and `docs/adr/` for architecture decisions.
