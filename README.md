# software-factory

An AI software factory for Kotlin applications (and their frontends), built on Claude Code. It speeds up starting a new app or a new feature, and frames the work with written specs, small tickets, TDD, automated checks and human-merged pull requests.

## What is in this repository

| Path | What it is |
|---|---|
| `.claude-plugin/marketplace.json` | The `software-factory` Claude Code plugin marketplace |
| `plugins/factory-core/` | The `factory-core` plugin, independent of the stack: ticket-to-PR agent flow, TDD, Given-When-Then, clean code, definition of done, shared coding rules, commit prefix and git guardrails |
| `plugins/kotlin-factory/` | The `kotlin-factory` plugin (depends on `factory-core`): Kotlin conventions, hexagonal DDD checked by Konsist, REST API design, the backend templates |
| `templates/ktor-api/` | A Ktor REST API template: Maven, Java 25, Domain-Driven Design in hexagonal modules (`domain`, `application`, `infrastructure-*`, `main`), Konsist, ktlint and detekt in a pre-commit hook, CI, agent and review workflows |
| `templates/spring-boot-api/` | The same with Spring Boot 4 (Spring MVC) instead of Ktor |
| `docs/setup.md` | One-time setup steps |
| `docs/workflow.md` | How a need becomes merged code |

## Install (per project, never global)

The plugins are enabled per project, not for every Claude Code session on the machine.

- **Projects created from the template** already declare the marketplaces and plugins in `.claude/settings.json`, but Claude Code does not install them by itself. Once per clone, open the project in Claude Code and accept the workspace trust dialog (this registers the marketplaces), quit, then run from the project's root:

```bash
claude plugin install mattpocock-skills@mattpocock --scope project
claude plugin install factory-core@software-factory --scope project
claude plugin install kotlin-factory@software-factory --scope project
```

  Start a new session (or `/reload-plugins`) and check `/plugin`: all three must show as enabled.
- **An existing project**: run these commands from the project's root. They write to the project's `.claude/settings.json`, which you commit:

```bash
claude plugin marketplace add mattpocock/skills --scope project
claude plugin marketplace add koimiyovo/software-factory --scope project
claude plugin install factory-core@software-factory --scope project
claude plugin install kotlin-factory@software-factory --scope project
```

Use `--scope local` instead to enable them in that project for you only, without committing anything (written to `.claude/settings.local.json`).

- **Starting a new project** (before any project exists): load the plugins and their dependencies for one session only (without its dependencies, `kotlin-factory` stays disabled), then scaffold:

```bash
git clone https://github.com/koimiyovo/software-factory ~/software-factory
git clone https://github.com/mattpocock/skills ~/mattpocock-skills
claude --plugin-dir ~/mattpocock-skills --plugin-dir ~/software-factory/plugins/factory-core --plugin-dir ~/software-factory/plugins/kotlin-factory
# then, in the session: /kotlin-factory:new-api (Ktor or Spring Boot)
```

Claude Code keeps the downloaded plugin files in its plugin cache under `~/.claude/plugins`, but they are only loaded in the projects that enable them.

`factory-core` depends on `mattpocock-skills` (grill-me, to-spec, to-tickets, code-review, domain-modeling, codebase-design, improve-codebase-architecture, diagnosing-bugs), which installs with it. Its `tdd` skill is denied in the templates' `.claude/settings.json` (`"permissions": {"deny": ["Skill(mattpocock-skills:tdd)"]}`): the factory's own `tdd` skill is the only one.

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
| DDD hexagonal modules: `XxxUseCase` → `XxxService`, adapters in `infrastructure-*` modules, value objects instead of primitives, framework-free domain and application | `hexagonal-architecture`, `domain-driven-design` skills | Maven module graph, Konsist tests |
| TDD (red, green, refactor), Given-When-Then | `tdd`, `given-when-then` skills | review |
| Kotlin idioms | `kotlin-idioms` skill | detekt, review |
| REST conventions, Problem Details errors, spec-first `openapi.yaml` contract | `rest-api-design` skill | `OpenApiCoverageTest`, `OpenApiContract` in route tests, review |
| Dependency hygiene | `dependency-hygiene` skill | Dependabot, weekly OWASP dependency-check |
| Commit messages start with `[<branch>]` | `commit-message-prefix` rule | `prepare-commit-msg` (adds it) and `commit-msg` (checks it) hooks, CI on every PR commit |
| Trunk-based, no commit or push on `main`, no force push, no skipped checks or hooks | `branch-per-change` skill, rules | `PreToolUse` git guard hook |
| Definition of done | `definition-of-done` skill | agent and review checklists |

## Skills

| Skill | Use |
|---|---|
| `factory-core:implement-ticket` | Agent: one issue to one pull request |
| `factory-core:review-pull-request` | Agent: review a PR against its ticket and the standards |
| `kotlin-factory:new-api` | Scaffold a new API from a template (Ktor or Spring Boot) |
| `factory-core:onboard-repo` | Connect a repository to the factory |
| `factory-core`: `tdd`, `given-when-then`, `clean-code`, `branch-per-change` | How code and tests are written |
| `factory-core`: `dependency-hygiene`, `definition-of-done` | Standards for every stack |
| `kotlin-factory`: `hexagonal-architecture`, `domain-driven-design`, `kotlin-idioms`, `rest-api-design` | Kotlin standards |

## License

Apache License 2.0, see [LICENSE](LICENSE). If you redistribute this factory or a work derived from it, keep the [NOTICE](NOTICE) file, which credits the original author.
