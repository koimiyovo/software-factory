---
name: new-api
description: Scaffold a new Kotlin REST API from a software factory template, with Ktor or Spring Boot 4 (Maven, Java 25, DDD hexagonal modules, Konsist, ktlint, detekt, CI, agent and review workflows). Use when the user wants to start a new API project.
disable-model-invocation: true
---

# New API

## Ask

1. The framework: Ktor (template `ktor-api`) or Spring Boot 4 (template `spring-boot-api`).
2. The project name (kebab-case, used for the folder and the parent Maven `artifactId`) and the base package (for example `com.kyovo.budget`).
3. Where to create it (default: a sibling folder of the current directory).

## Scaffold

1. Copy `${CLAUDE_PLUGIN_ROOT}/../../templates/<template>` if it exists (the factory copy is then `${CLAUDE_PLUGIN_ROOT}/../..`); otherwise clone the factory with `git clone --depth 1 https://github.com/koimiyovo/software-factory /tmp/software-factory` and copy `templates/<template>`. Include the hidden files (`.github`, `.claude`, `.githooks`, `.mvn`, `.editorconfig`, `.gitignore`).
2. Replace `com.kyovo.template` with the chosen package everywhere: the groupId in every `pom.xml`, the Kotlin `package` and `import` lines, the `BASE_PACKAGE` constants of the architecture tests, and for Ktor the shade `mainClass`, for Spring the `scanBasePackages` of `main/.../Application.kt`. Move the source folders to match. Replace the template name as the parent `artifactId` (and, for Spring, `spring.application.name` in `main/src/main/resources/application.yml`) with the project name, and the `info.title` of `infrastructure-api/src/main/resources/openapi.yaml` with a readable project title.
3. `git init -b main`, then bring every version to its latest stable release, so Dependabot has nothing to report on day one. From the factory copy you used in step 1:
   - `plugins/factory-core/scripts/refresh-action-versions.sh <project>`: each `uses: owner/action@vN` of the workflows to the action's latest major tag;
   - `plugins/kotlin-api-factory/scripts/refresh-maven-versions.sh <project>`: each version property of the poms to its latest stable release (no alpha, beta, RC or milestone).
4. Run `./mvnw verify`: it must pass, and it installs the pre-commit hook (`core.hooksPath=.githooks`). If it fails because of an updated version, fix the code when the fix is small; otherwise put that one property back to the template's version and tell the user which update was left out and why.
5. Tell the user to install the plugins in the new project, from its root: `claude plugin install mattpocock-skills@mattpocock --scope project`, `claude plugin install factory-core@software-factory --scope project`, `claude plugin install kotlin-core@software-factory --scope project` and `claude plugin install kotlin-api-factory@software-factory --scope project` (after accepting the trust dialog once).
6. Commit, and tell the user to create the GitHub repository and push.

## Then, on the GitHub repository

Hand over to the onboard-repo skill for the labels, secrets and board steps.
