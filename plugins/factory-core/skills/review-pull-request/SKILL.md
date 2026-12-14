---
name: review-pull-request
description: Review a pull request against its ticket and the factory standards, and post the findings on GitHub. Used by the Review workflow on every pull request; also usable locally.
---

# Review a pull request

1. Read the PR (`gh pr view <number>`) and the issue it closes (`gh issue view <issue>`).
2. Run the `mattpocock-skills:code-review` skill on the PR diff against `origin/main`, on its two axes:
   - **Spec**: does the change do what the ticket's acceptance criteria ask, no more, no less? Check the PR's **Acceptance criteria → tests** table: one row per Given line of the ticket, each test listed exists in the diff and really shows that criterion. A missing row or a test that does not prove its criterion is blocking.
   - **Standards**: the factory-core rules (block bodies, no comments, no default parameters, one type per file, immutability, dead code, read like a book, commit message prefix, trunk-based) and its clean-code, dependency-hygiene and definition-of-done skills; plus the rules and skills of each stack plugin the diff touches (kotlin-core: kotlin-conventions, architecture-boundaries, no `!!`, hexagonal-architecture, domain-driven-design, kotlin-idioms; kotlin-api-factory: rest-api-design; android-factory: android-conventions, android-architecture; angular-factory: angular-conventions, frontend-architecture, angular-hexagonal).
3. Add a security pass: input validation at the edge, no secrets or personal data in code or logs, no injection (SQL, command, path), errors that leak no internals.
4. Challenge every `// Why:` comment: keep it only if the code cannot say it; otherwise ask to rename or extract instead.
5. Post one inline comment per concrete finding on the line concerned. Every finding names the rule it breaks, so the author learns the rule, not just the fix:
   ```
   **[clean-code › Functions › No flag arguments]** should fix
   `render(isSummary)` does two things depending on a boolean.
   Suggested fix: split into `renderSummary()` and `renderDetails()`.
   ```
   The reference is the rule file or the skill, then its section and its bullet (`no-comments`, `domain-driven-design › Rules › No primitives outside value objects`, `rest-api-design › Status codes`). A finding that matches no written rule says so (`[no written rule]`) and suggests adding one. Skip style nits that the linters (ktlint, detekt, ESLint, Prettier) already check.
6. Post one summary comment (`gh pr comment`): verdict (ready to merge / changes needed), findings grouped by severity (blocking, should fix, optional), each with its rule reference, and the definition-of-done items not met.

Do not approve, merge, push or edit code. The human decides.
