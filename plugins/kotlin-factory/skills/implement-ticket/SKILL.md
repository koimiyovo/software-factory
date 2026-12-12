---
name: implement-ticket
description: Implement one GitHub issue end to end as the factory agent, from branch to pull request. Used by the Agent workflow when an issue is labeled ready-for-agent; also usable locally with an issue number.
---

# Implement a ticket

You implement exactly one ticket and open one pull request. A human reviews and merges it.

## 1. Understand

1. `gh issue view <number> --comments`. Read the acceptance criteria, the blocking tickets and any linked spec.
2. If a ticket it is blocked by is still open, or the acceptance criteria are missing or contradictory: comment on the issue explaining what is missing, remove the `ready-for-agent` label (`gh issue edit <number> --remove-label ready-for-agent --add-label needs-info`) and stop. Do not guess.
3. Read `CLAUDE.md`, the glossary and the ADRs touching the area.

## 2. Build it

1. Create the branch with the branch-per-change skill: `feat/<number>-<short-description>` or `fix/<number>-<short-description>`.
2. Place the code with the hexagonal-architecture skill. For endpoints, follow rest-api-design. For dependencies, dependency-hygiene.
3. Work test-first with the tdd and given-when-then skills, one acceptance criterion at a time. Commit after each green step with a message saying the behaviour added.
4. Stay inside the ticket. Anything else you notice goes into a comment on the issue, not into the code.

## 3. Check it

1. Run `./mvnw verify` until it passes. Commits run ktlint and detekt in the pre-commit hook: if a commit is refused, run `./mvnw ktlint:format`, fix the detekt findings and commit again. Never skip, disable or delete a test, a lint rule or an architecture check to get green. If you cannot make it pass, open the PR as a draft and explain what fails.
2. Go through the definition-of-done skill line by line.

## 4. Hand over

1. `git push -u origin <branch>`.
2. `gh pr create --base main --title "<ticket title>" --body "<body>"`, with a body that has: Summary, How it was tested, `Closes #<number>`, and any definition-of-done item not met.
3. Comment on the issue with the PR link.
