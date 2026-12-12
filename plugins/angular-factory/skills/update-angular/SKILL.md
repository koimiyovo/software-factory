---
name: update-angular
description: Update Angular in a factory frontend module to the latest stable version with ng update, make ./mvnw verify pass, and open a PR. Used by the weekly Angular update workflow; also when the user asks to update Angular.
---

# Update Angular

The factory always follows the latest stable Angular, never `next` or release candidates.

1. Create the branch named in the request (`chore/angular-<version>`), or `chore/angular-<version>` from `main` (branch-per-change skill).
2. Run `./mvnw -B -ntp -pl frontend generate-resources`: it installs `frontend/node` and runs `npm ci`, which the pre-commit hook needs. Use `npm` from `PATH` (in a workflow, `actions/setup-node`; on a workstation, put `frontend/node` first in `PATH`).
3. Run `npm --prefix frontend run ng -- update @angular/core @angular/cli` (it runs `ng` inside `frontend/`), then `ng update` again the same way for each other Angular package it lists (`@angular/material`, `angular-eslint`…). Let the migrations run; commit after each `ng update`. Check that `frontend/pom.xml` `node.version` still satisfies the `engines` of `@angular/core`; if not, set it to the latest Node LTS.
4. Run `./mvnw verify`. Fix what breaks: follow the migration notes, keep the factory rules (angular-conventions, frontend-architecture). Never disable a lint rule, a test or a Knip check to get green.
5. Open a PR titled `Update Angular to <version>`, listing the packages updated, the migrations that ran and the code you changed by hand.
