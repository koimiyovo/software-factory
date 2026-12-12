# software-factory

An AI software factory for Kotlin applications, built on Claude Code. It speeds up starting a new app or a new feature, and frames the work with written specs, small tickets, test-first code, automated checks and human-merged pull requests.

## What is in this repository

| Path | What it is |
|---|---|
| `.claude-plugin/marketplace.json` | The `software-factory` Claude Code plugin marketplace |
| `plugins/kotlin-factory/` | The `kotlin-factory` plugin: coding rules, skills and git guardrails |
| `templates/ktor-api/` | A Ktor REST API template: Maven, Java 25, hexagonal modules, Konsist, ktlint and detekt in a pre-commit hook, CI, agent and review workflows |
| `docs/setup.md` | One-time setup steps |
| `docs/workflow.md` | How a need becomes merged code |

## Install

```bash
claude plugin marketplace add mattpocock/skills
claude plugin marketplace add koimiyovo/software-factory
claude plugin install kotlin-factory@software-factory
```

Or in a Claude Code session:

```
/plugin install kotlin-factory --marketplace koimiyovo/software-factory
```

`kotlin-factory` depends on `mattpocock-skills` (grill-me, to-spec, to-tickets, code-review, domain-modeling, codebase-design, improve-codebase-architecture, diagnosing-bugs), which installs with it.

## The flow in one picture

```
grill-me ──► to-spec ──► to-tickets ──► GitHub issues (Backlog)
                                              │ human moves to Ready
                                              ▼
                                  label "ready-for-agent"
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
| Block bodies, no default parameters, no comments, no `!!` | rules loaded at session start | Konsist tests, detekt |
| Hexagonal layering, framework-free domain | `hexagonal-architecture` skill | Konsist tests |
| Test-first, Given-When-Then | `tdd`, `given-when-then` skills | review |
| Kotlin idioms | `kotlin-idioms` skill | detekt, review |
| REST conventions, Problem Details errors | `rest-api-design` skill | tests, review |
| Dependency hygiene | `dependency-hygiene` skill | Dependabot, weekly OWASP dependency-check |
| Trunk-based, no commit or push on `main`, no force push, no skipped checks or hooks | `branch-per-change` skill, rules | `PreToolUse` git guard hook |
| Definition of done | `definition-of-done` skill | agent and review checklists |

## Skills

| Skill | Use |
|---|---|
| `implement-ticket` | Agent: one issue to one pull request |
| `review-pull-request` | Agent: review a PR against its ticket and the standards |
| `new-ktor-api` | Scaffold a new API from the template |
| `onboard-repo` | Connect a repository to the factory |
| `tdd`, `given-when-then`, `branch-per-change` | How code and tests are written |
| `hexagonal-architecture`, `kotlin-idioms`, `rest-api-design`, `dependency-hygiene`, `definition-of-done` | Standards |
