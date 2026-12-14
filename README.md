# software-factory

An AI software factory for Kotlin applications (APIs, their Angular frontends, Android apps), built on Claude Code. It speeds up starting a new app or a new feature, and frames the work with written specs, small tickets, TDD, automated checks and human-merged pull requests.

## What is in this repository

| Path | What it is |
|---|---|
| `.claude-plugin/marketplace.json` | The `software-factory` Claude Code plugin marketplace |
| `plugins/factory-core/` | The `factory-core` plugin, independent of the stack: ticket-to-PR agent flow, TDD, Given-When-Then, clean code, definition of done, shared coding rules, commit prefix and git guardrails |
| `plugins/kotlin-core/` | The `kotlin-core` plugin (depends on `factory-core`), shared by every Kotlin stack: Kotlin conventions, hexagonal DDD checked by Konsist, Kotlin idioms |
| `plugins/kotlin-api-factory/` | The `kotlin-api-factory` plugin (depends on `kotlin-core`): REST API design, the backend templates |
| `plugins/android-factory/` | The `android-factory` plugin (depends on `kotlin-core`): the Android app template, Android conventions, the Android architecture skill, an emulator skill |
| `plugins/angular-factory/` | The `angular-factory` plugin (depends on `factory-core`): an Angular frontend module added to an API project, on the latest stable Angular, with light hexagonal features checked by ESLint |
| `templates/ktor-api/` | A Ktor REST API template: Maven, Java 25, Domain-Driven Design in hexagonal modules (`domain`, `application`, `infrastructure-*`, `main`), Konsist, ktlint and detekt in a pre-commit hook, CI, agent and review workflows |
| `templates/spring-boot-api/` | The same with Spring Boot 4 (Spring MVC) instead of Ktor |
| `templates/android-app/` | A Jetpack Compose Android app template: Gradle, Java 25, the same hexagonal modules (`domain`, `application`, `infrastructure-ui`, `infrastructure-system`, `main`), Hilt, Robolectric, Konsist, Android Lint, ktlint with the Compose rules and detekt in a pre-commit hook, CI, agent and review workflows |
| `docs/setup.md` | One-time setup steps |
| `docs/workflow.md` | How a need becomes merged code |

## Install (per project, never global)

The plugins are enabled per project, not for every Claude Code session on the machine.

- **Projects created from the template** already declare the marketplaces and plugins in `.claude/settings.json`, but Claude Code does not install them by itself. Once per clone, open the project in Claude Code and accept the workspace trust dialog (this registers the marketplaces), quit, then run from the project's root:

```bash
claude plugin install mattpocock-skills@mattpocock --scope project
claude plugin install factory-core@software-factory --scope project
claude plugin install kotlin-core@software-factory --scope project
claude plugin install kotlin-api-factory@software-factory --scope project
```

  Start a new session (or `/reload-plugins`) and check `/plugin`: all three must show as enabled.
- **An existing project**: run these commands from the project's root. They write to the project's `.claude/settings.json`, which you commit:

```bash
claude plugin marketplace add mattpocock/skills --scope project
claude plugin marketplace add koimiyovo/software-factory --scope project
claude plugin install factory-core@software-factory --scope project
claude plugin install kotlin-core@software-factory --scope project
claude plugin install kotlin-api-factory@software-factory --scope project
```

A project with a frontend also installs `angular-factory@software-factory` the same way. An Android app installs `android-factory@software-factory` instead of `kotlin-api-factory@software-factory`.

Use `--scope local` instead to enable them in that project for you only, without committing anything (written to `.claude/settings.local.json`).

- **Starting a new project** (before any project exists): load the plugins and their dependencies for one session only (without its dependencies, `kotlin-api-factory` stays disabled), then scaffold:

```bash
git clone https://github.com/koimiyovo/software-factory ~/software-factory
git clone https://github.com/mattpocock/skills ~/mattpocock-skills
claude --plugin-dir ~/mattpocock-skills --plugin-dir ~/software-factory/plugins/factory-core --plugin-dir ~/software-factory/plugins/kotlin-core --plugin-dir ~/software-factory/plugins/kotlin-api-factory
# then, in the session: /kotlin-api-factory:new-api (Ktor or Spring Boot)
# for an Android app, load ~/software-factory/plugins/android-factory instead of kotlin-api-factory, then /android-factory:new-android-app
```

Claude Code keeps the downloaded plugin files in its plugin cache under `~/.claude/plugins`, but they are only loaded in the projects that enable them.

**Projects that installed `kotlin-factory`** (before 0.9.0): the plugin was split into `kotlin-core` and `kotlin-api-factory`. In `.claude/settings.json` and in the `plugins:` list of the `agent`, `claude` and `review` workflows, replace `kotlin-factory@software-factory` with `kotlin-core@software-factory` and `kotlin-api-factory@software-factory`, then run `claude plugin uninstall kotlin-factory@software-factory --scope project` and install the two new plugins.

`factory-core` depends on `mattpocock-skills` (grill-me, to-spec, to-tickets, code-review, domain-modeling, codebase-design, improve-codebase-architecture, diagnosing-bugs), which installs with it. Its `tdd` skill is denied in the templates' `.claude/settings.json` (`"permissions": {"deny": ["Skill(mattpocock-skills:tdd)"]}`): the factory's own `tdd` skill is the only one.

## Frontend (Angular)

`/angular-factory:new-frontend` adds a `frontend` Maven module to an API project, so `./mvnw verify` stays the only gate: Maven downloads Node (latest LTS) into `frontend/node`, runs `npm ci`, then ESLint and Prettier, Knip, the Vitest tests and the production build. Nothing is installed globally.

- **Always the latest Angular**: the scaffold runs `ng new` with `@angular/cli@latest` (zoneless, Vitest, strict TypeScript), then applies the factory overlay. The factory CI rebuilds the three variants every week to catch a new Angular release early. In each project, the weekly `Angular update` workflow runs `ng update` through the agent and opens a PR when a new stable version is out; Dependabot handles the rest of npm and leaves Angular majors to that workflow.
- **UI option chosen at scaffold time**: neutral (plain SCSS), Angular Material or Tailwind CSS.
- **Architecture**: `src/app/features/<feature>/{domain,application,infrastructure,ui}`; ports are abstract classes bound in `app.config.ts`. ESLint `eslint-plugin-boundaries` fails the build on a wrong import.
- **Contract**: the API types are generated from `infrastructure-api/src/main/resources/openapi.yaml` by `@hey-api/openapi-ts` before each build, lint and test. They are not committed.
- **Development**: `npm start` in `frontend/` (with `frontend/node` on the `PATH`) serves the app and proxies `/api` and `/health` to the API on port 8080.
- **Not covered yet**: authentication, SSR, PWA, end-to-end tests, i18n, deployment, coverage thresholds.

## Always the latest versions

A new project starts on the latest stable release of everything Dependabot watches: `new-api` updates the GitHub Actions of the workflows (`factory-core/scripts/refresh-action-versions.sh`) and the Maven version properties (`kotlin-api-factory/scripts/refresh-maven-versions.sh`, no pre-releases), and `new-frontend` updates the npm packages with npm-check-updates (peer-compatible). Dependabot also runs on this repository's templates, so they stay current between projects.

## The flow in one picture

```
grill-me ──► to-spec ──► to-tickets ──► GitHub issues (Backlog)
                                              │ human moves to Ready
                                              ▼
                    human adds the label "agent:implement"
                                              │ Agent workflow (Claude Code Action)
                                              ▼
                     branch ─► TDD ─► ./mvnw verify ─► pull request
                                              │ CI + Review workflow
                                              ▼
                                        human merges
```

## What the plugin enforces

| Practice | Asked by | Enforced by |
|---|---|---|
| Formatting (ktlint `intellij_idea` style) and static analysis | `.editorconfig`, detekt config | pre-commit hook, CI backstop |
| Block bodies, no default parameters, no `!!`, one type per file | `factory-core` rules, `kotlin-conventions` rule | Konsist tests, detekt |
| Code that reads like a book: intention-revealing names, small functions, stepdown order (callers before callees) | `read-like-a-book` rule, `clean-code` skill | Konsist (order), review (names) |
| No comments, except a justified one-line `// Why: ...` | `no-comments` rule | Konsist, review |
| Immutability: `val` properties, no mutable collection in public signatures, immutable data classes | `immutability` rule | Konsist, detekt |
| No dead code: every type, function, private member, parameter and variable is used by production code | `dead-code` rule | Konsist, detekt |
| DDD hexagonal modules: `XxxUseCase` → `XxxService`, adapters in `infrastructure-*` modules, value objects instead of primitives, framework-free domain and application | `hexagonal-architecture`, `domain-driven-design` skills | Maven or Gradle module graph, Konsist tests |
| TDD (red, green, refactor), Given-When-Then | `tdd`, `given-when-then` skills | review |
| Kotlin idioms | `kotlin-idioms` skill | detekt, review |
| Android: screens as Route + stateless Screen + UiState + ViewModel, Hilt only in `main` and the UI and system adapters, only `modifier: Modifier = Modifier` as a default parameter, private previews | `android-conventions` rule, `android-architecture` skill | Konsist, ktlint with the Compose rules, Android Lint (warnings as errors) |
| REST conventions, Problem Details errors, spec-first `openapi.yaml` contract | `rest-api-design` skill | `OpenApiCoverageTest`, `OpenApiContract` in route tests, review |
| Dependency hygiene | `dependency-hygiene` skill | Dependabot, weekly OWASP dependency-check |
| Commit messages start with `[<branch>]` | `commit-message-prefix` rule | `prepare-commit-msg` (adds it) and `commit-msg` (checks it) hooks, CI on every PR commit |
| Trunk-based, no commit or push on `main`, no force push, no skipped checks or hooks | `branch-per-change` skill, rules | `PreToolUse` git guard hook |
| Angular: block bodies, no comments, no default parameters, one class per file, `readonly` properties and signals, stepdown order, strict types, OnPush, accessible templates | `angular-conventions` rule | ESLint (factory rules `stepdown` and `no-comments`, typescript-eslint strict, angular-eslint), TypeScript `strict`, `strictTemplates` |
| Angular: feature layers `domain`, `application`, `infrastructure`, `ui` | `frontend-architecture` rule, `angular-hexagonal` skill | ESLint `boundaries/dependencies` |
| Angular: no dead code, no unused dependency | `angular-conventions` rule | Knip, TypeScript `noUnusedLocals`, `noUnusedParameters` |
| npm vulnerabilities | `dependency-hygiene` skill | `npm audit --omit=dev --audit-level=high` in CI, Dependabot |
| Definition of done | `definition-of-done` skill | agent and review checklists |

## Skills

| Skill | Use |
|---|---|
| `factory-core:implement-ticket` | Agent: one issue to one pull request |
| `factory-core:review-pull-request` | Agent: review a PR against its ticket and the standards |
| `kotlin-api-factory:new-api` | Scaffold a new API from a template (Ktor or Spring Boot) |
| `android-factory:new-android-app` | Scaffold a new Android app from the template |
| `android-factory:run-on-emulator` | Install the app on an emulator and drive it (on the user's machine) |
| `angular-factory:new-frontend` | Add an Angular frontend module to an API project (neutral, Material or Tailwind) |
| `angular-factory:update-angular` | Agent: update Angular to the latest stable version |
| `factory-core:onboard-repo` | Connect a repository to the factory |
| `factory-core`: `tdd`, `given-when-then`, `clean-code`, `branch-per-change` | How code and tests are written |
| `factory-core`: `dependency-hygiene`, `definition-of-done` | Standards for every stack |
| `kotlin-core`: `hexagonal-architecture`, `domain-driven-design`, `kotlin-idioms` | Kotlin standards |
| `kotlin-api-factory`: `rest-api-design` | REST API standards |
| `android-factory`: `android-architecture` | Android standards: screens, ViewModels, Hilt, Room, WorkManager, tests |
| `angular-factory`: `angular-hexagonal` | Angular standards |

## License

Apache License 2.0, see [LICENSE](LICENSE). If you redistribute this factory or a work derived from it, keep the [NOTICE](NOTICE) file, which credits the original author.
