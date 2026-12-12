---
name: new-spring-boot-api
description: Scaffold a new Kotlin Spring Boot 4 REST API from the software factory template (Maven, Java 25, hexagonal modules, Konsist, ktlint, detekt, CI, agent and review workflows). Use when the user wants to start a new API project with Spring Boot.
disable-model-invocation: true
---

# New Spring Boot API

## Ask

1. The project name (kebab-case, used for the folder and the Maven `artifactId`) and the base package (for example `com.kyovo.budget`).
2. Where to create it (default: a sibling folder of the current directory).

## Scaffold

1. Copy `${CLAUDE_PLUGIN_ROOT}/../../templates/spring-boot-api` if it exists; otherwise clone the factory with `git clone --depth 1 https://github.com/koimiyovo/software-factory /tmp/software-factory` and copy `templates/spring-boot-api`. Include the hidden files (`.github`, `.claude`, `.githooks`, `.mvn`, `.editorconfig`, `.gitignore`).
2. Replace the `com.kyovo.template` groupId and package everywhere (pom files, Kotlin `package` and `import` lines, the `spring.application.name` in `application.yml`, the Konsist layer names) with the chosen package, and move the source folders to match. Replace `spring-boot-api` as the parent `artifactId` with the project name.
3. `git init -b main`, then run `./mvnw verify`: it must pass, and it installs the pre-commit hook (`core.hooksPath=.githooks`).
4. Tell the user to install the plugins in the new project, from its root: `claude plugin install mattpocock-skills@mattpocock --scope project` and `claude plugin install kotlin-factory@software-factory --scope project` (after accepting the trust dialog once).
5. Commit, and tell the user to create the GitHub repository and push.

## Then, on the GitHub repository

Hand over to the onboard-repo skill for the labels, secrets and board steps.
