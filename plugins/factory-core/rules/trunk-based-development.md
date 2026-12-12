# Trunk-based development

`main` is the trunk. It always builds and the project's verification (`./mvnw verify`, or `./gradlew test` on Gradle projects) always passes on it.

- Work happens on short-lived branches, one per ticket, bug or feature (see the `branch-per-change` skill).
- A branch lives hours, not days. Cut a big feature into small tickets that each leave `main` working.
- A half-finished feature must not change what the user sees: keep it unreachable until it is complete.
- Before opening a pull request: verification passes on the branch and the branch is up to date with `main`.
- Never commit to `main` directly, never force-push, and never merge into `main`: a human merges pull requests.
