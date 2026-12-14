---
name: new-frontend
description: Add an Angular frontend module (latest stable Angular, TypeScript strict, zoneless, signals, light hexagonal features, ESLint, Knip, Vitest and Testing Library, types generated from openapi.yaml, npm audit) to a factory Kotlin API project. Use when the user wants a web frontend for a factory project.
disable-model-invocation: true
---

# New frontend

Adds `frontend/`, a Maven module of the API project: `./mvnw verify` installs Node and the packages, then lints, runs Knip, tests, checks accessibility (Playwright + axe-core) and builds it. Node is downloaded by Maven into `frontend/node`; nothing is installed globally.

## Ask

The UI option, one of:

- `neutral`: plain SCSS, no component library.
- `material`: Angular Material (`ng add @angular/material`).
- `tailwind`: Tailwind CSS (`ng add tailwindcss`).

## Check

Run from the project root. It must be a factory API project: `pom.xml`, `mvnw`, `infrastructure-api/src/main/resources/openapi.yaml`, and no `frontend/` yet. Work on a `feature/` branch (branch-per-change skill).

## Scaffold

1. Find the scaffold: `${CLAUDE_PLUGIN_ROOT}/scaffold/scaffold-frontend.sh` if it exists; otherwise clone the factory with `git clone --depth 1 https://github.com/koimiyovo/software-factory /tmp/software-factory` and use `plugins/angular-factory/scaffold/scaffold-frontend.sh`.
2. Run `scaffold-frontend.sh <project-root> <ui-option>`. It:
   - writes `frontend/pom.xml` (frontend-maven-plugin, latest Node LTS) and adds the module to the root `pom.xml`;
   - creates the workspace with `@angular/cli@latest` (`ng new`: zoneless, Vitest, SCSS, routing, no SSR);
   - adds angular-eslint, eslint-plugin-boundaries, Knip, `@hey-api/openapi-ts`, Testing Library, Playwright with axe-core and lint-staged, then the factory overlay: `eslint.config.js` with the factory rules, `knip.json`, `proxy.conf.json`, `playwright.config.ts`, the axe-core accessibility test in `e2e/` and the example `health` feature;
   - applies the UI option;
   - adds `.githooks/pre-commit-frontend`, the npm entry of `.github/dependabot.yml`, the `angular-update.yml` workflow, and enables `angular-factory@software-factory` in `.claude/settings.json` and the agent workflows.
3. Run `./mvnw verify`: it must pass.
4. Tell the user to install the plugin in the project, from its root: `claude plugin install angular-factory@software-factory --scope project`.
5. Commit and open a PR.

## Then

- `cd frontend && PATH="$PWD/node:$PATH" npm start` serves the app on http://localhost:4200 and proxies `/api` and `/health` to the API on port 8080.
- New screens follow the `angular-hexagonal` skill. A ticket that changes the API changes `openapi.yaml` first; the frontend types follow at the next build.
