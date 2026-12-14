---
name: definition-of-done
description: The checklist a change must pass before a pull request is opened. Use right before opening or updating a pull request, and when reviewing one.
---

# Definition of done

Go through every line. If one fails, fix it before opening the PR; if it cannot be fixed, say so in the PR body.

## Behaviour

- [ ] Every acceptance criterion of the ticket (Given-When-Then) is met and covered by at least one test with the same story.
- [ ] Nothing outside the ticket's scope changed. A needed extra change gets its own ticket.
- [ ] A half-finished feature is unreachable for users.

## Quality gates

- [ ] `./mvnw verify` passes (tests, architecture checks, and the frontend checks when there is a frontend) and every commit went through the pre-commit hook (the stack's linters). Never `--no-verify`.
- [ ] Tests were written first (tdd skill) and follow given-when-then.
- [ ] No rule weakened: no test, lint rule or architecture check disabled, skipped or deleted to get green.

## Code

- [ ] The code reads like a book (clean-code skill): intention-revealing names from the glossary, small functions, stepdown order, no comment except a justified `// Why:`.
- [ ] Factory rules respected: block bodies, no comments, no default parameters, one type per file, immutability, no dead code, commit messages prefixed with `[<branch>]`, and the rules of the stack plugin.
- [ ] Kotlin: code sits in the right module with the right names (hexagonal-architecture skill) and the model follows domain-driven-design: value objects instead of primitives, rules in the aggregates.
- [ ] Kotlin: endpoints follow rest-api-design, including Problem Details errors; `openapi.yaml` describes them and every route test checks its response with `OpenApiContract`.
- [ ] Angular: code sits in the right feature and layer (angular-hexagonal skill); components are standalone, OnPush, signal-based and accessible; no `any`; API types come from the generated `src/generated/api`, never written by hand.
- [ ] Angular: every new screen is in the `screens` list of `frontend/e2e/accessibility.spec.ts` (axe-core, WCAG 2.2 AA, light and dark), and no information relies on color alone.
- [ ] Angular: every acceptance criterion visible on screen has a Testing Library test that queries by role, as a user would.
- [ ] A vertical slice that spans the API and the screen changes `openapi.yaml` first, then the backend and the frontend in the same PR.
- [ ] No new dependency without the dependency-hygiene justification.
- [ ] No secret, token, personal data or credentials in code, config, tests or logs.

## Knowledge

- [ ] New domain words added to the glossary; an architecture decision gets an ADR in `docs/adr/` (mattpocock-skills:domain-modeling).

## Pull request

- [ ] Branch named after the ticket (`feature/42-...` or `fix/42-...`), up to date with `main`.
- [ ] PR body: what changed and why, the Acceptance criteria → tests table, how it was tested, `Closes #<issue>`, and any deviation from this checklist.
