---
name: implement-ticket
description: Implement one GitHub issue end to end as the factory agent, from branch to pull request. Used by the Agent workflow when a human adds the agent:implement label to an issue; also usable locally with an issue number.
---

# Implement a ticket

You implement exactly one ticket and open one pull request. A human reviews and merges it.

## 1. Understand

1. `gh issue view <number> --comments`. If the issue is a spec (it has sub-issues or describes a whole feature rather than one slice), comment that specs are not implemented directly, remove `agent:implement` and stop.
2. Read the acceptance criteria, the blocking tickets and any linked spec.
3. If a ticket it is blocked by is still open, or the acceptance criteria are missing or contradictory: comment on the issue explaining what is missing, remove the trigger label (`gh issue edit <number> --remove-label agent:implement --add-label needs-info`) and stop. Do not guess.
4. Read `CLAUDE.md`, the glossary and the ADRs touching the area.

## 2. Build it

1. Create the branch with the branch-per-change skill: `feature/<number>-<short-description>` or `fix/<number>-<short-description>`.
2. Use the skills of the stack you touch. Kotlin (kotlin-core): model with domain-driven-design, place with hexagonal-architecture; Kotlin API (kotlin-api-factory): design endpoints with rest-api-design. Android (android-factory): place screens, ViewModels and Android adapters with android-architecture. Angular frontend (angular-factory): place with angular-hexagonal. For dependencies, dependency-hygiene.
3. Work test-first with the tdd and given-when-then skills, one acceptance criterion at a time. In the refactor step, apply the clean-code skill: names, small functions, stepdown order. Commit after each green step with a message saying the behaviour added; the hooks prefix it with `[<branch>]` (commit-message-prefix rule).
4. Stay inside the ticket. Anything else you notice goes into a comment on the issue, not into the code.

## 3. Check it

1. Run `./mvnw verify` until it passes. Commits run ktlint and detekt in the pre-commit hook: if a commit is refused, run `./mvnw ktlint:format`, fix the detekt findings and commit again. Never skip, disable or delete a test, a lint rule or an architecture check to get green. If you cannot make it pass, open the PR as a draft and explain what fails.
2. Go through the definition-of-done skill line by line.

## 4. Hand over

1. `git push -u origin <branch>`.
2. `gh pr create --base main --title "<ticket title>" --body "<body>"`, with a body that has: Summary, an **Acceptance criteria → tests** table, How it was tested, `Closes #<number>`, and any definition-of-done item not met. The table has one row per Given line of the ticket, in the ticket's order, with the tests that cover it and where they are:

   ```
   | Acceptance criterion | Tests |
   |---|---|
   | Given a blank title, when I create the task, then I get 400 | `domain/.../TaskTitleTest.kt` › `given a blank value when building a title then it is rejected`<br>`infrastructure-api/.../CreateTaskRouteTest.kt` › `given a blank title when posting a task then it answers bad request` |
   ```

   A criterion without a test is written `none` with the reason; the review treats it as blocking unless the reason holds.
3. Comment on the issue with the PR link.
