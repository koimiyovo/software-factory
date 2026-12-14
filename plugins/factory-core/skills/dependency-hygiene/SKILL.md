---
name: dependency-hygiene
description: Add, upgrade or remove a third-party dependency safely (justify it, centralize its version, check license and vulnerabilities). Use before touching any dependency in a pom.xml or Gradle file.
---

# Dependency hygiene

## Before adding a dependency

1. Check whether the JDK, the Kotlin stdlib or a dependency already present does the job. Prefer that.
2. If a new library is needed, state in the PR why, which alternatives were considered, its license (MIT, Apache-2.0, BSD are fine; anything else, ask the user) and that it is actively maintained.
3. Ask the user before adding a dependency the ticket did not foresee.

## How

- Versions live in one place: the parent `pom.xml` `<properties>` and `<dependencyManagement>` (or the Gradle version catalog). Modules declare dependencies without versions.
- Prefer a BOM when the library offers one (Ktor, JUnit, Jackson).
- Use the narrowest scope (`test` for test-only libraries) and the innermost module that needs it. Never add a framework to `domain`.
- No snapshot, milestone or release-candidate versions on `main`.

## Upgrades and vulnerabilities

- A new project starts with every version at its latest stable release: `new-api` and `new-frontend` run `refresh-action-versions.sh` (GitHub Actions), `refresh-maven-versions.sh` (Maven properties) and npm-check-updates (npm), so Dependabot has nothing to report on day one. The factory repository runs Dependabot on its own templates too.
- Dependabot opens weekly upgrade PRs; treat them as any PR: verification must pass.
- With a frontend, CI runs `npm audit --omit=dev --audit-level=high` on every PR: a high or critical vulnerability in a production npm package fails it. Fix with `npm update <package>` or an upgrade; dev tooling is left to Dependabot. Angular majors come from the weekly `Angular update` workflow, not Dependabot.
- The weekly `Dependency check` workflow (OWASP dependency-check) fails on CVSS 7 or more. Fix by upgrading; if no fix exists, open an issue that explains the risk and the mitigation, and ask the user before suppressing anything.
