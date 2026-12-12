---
name: review-pull-request
description: Review a pull request against its ticket and the factory standards, and post the findings on GitHub. Used by the Review workflow on every pull request; also usable locally.
---

# Review a pull request

1. Read the PR (`gh pr view <number>`) and the issue it closes (`gh issue view <issue>`).
2. Run the `mattpocock-skills:code-review` skill on the PR diff against `origin/main`, on its two axes:
   - **Spec**: does the change do what the ticket's acceptance criteria ask, no more, no less? Is each criterion covered by a Given-When-Then test?
   - **Standards**: the factory rules (block bodies, no comments, no default parameters, no `!!`, one class per file, read like a book, architecture boundaries, commit message prefix, trunk-based), and the clean-code, hexagonal-architecture, domain-driven-design, kotlin-idioms, rest-api-design, dependency-hygiene and definition-of-done skills.
3. Add a security pass: input validation at the edge, no secrets or personal data in code or logs, no injection (SQL, command, path), errors that leak no internals.
4. Challenge every `// Why:` comment: keep it only if the code cannot say it; otherwise ask to rename or extract instead.
5. Post one inline comment per concrete finding on the line concerned, with the fix you suggest. Skip style nits that ktlint or detekt already check.
6. Post one summary comment (`gh pr comment`): verdict (ready to merge / changes needed), findings grouped by severity (blocking, should fix, optional), and the definition-of-done items not met.

Do not approve, merge, push or edit code. The human decides.
