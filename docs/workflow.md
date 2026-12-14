# From a need to merged code

1. **Specify.** In Claude Code, in the repository: `/mattpocock-skills:grill-me <the need>`. Answer the rounds until the design is shared. Then `/mattpocock-skills:to-spec` publishes the spec as a GitHub issue.
2. **Split.** `/mattpocock-skills:to-tickets <spec issue>` proposes vertical-slice tickets with blocking edges. Adjust the granularity, then let it publish them. Each ticket carries Given-When-Then acceptance criteria. They land in **Backlog**.
3. **Plan.** Move the tickets you accept to **Ready**, in the order you want them built.
4. **Hand to the agent.** Add the `agent:implement` label to the next unblocked ticket (and move its card to **Agent**). The Agent workflow runs the `implement-ticket` skill: branch, TDD, `./mvnw verify`, definition of done, pull request with `Closes #N`. If the ticket is unclear, it comments, swaps `agent:implement` for `needs-info` and stops. Never put `agent:implement` on the spec issue.
   When the agent finishes, it posts a **ticket report** comment on the PR (or on the issue if it stopped): lead time, agent duration, turns, estimated cost, tokens, PR size (flagged above 400 lines), acceptance criteria versus tests added. Each CI run on the PR adds a row, so the first row tells whether the first push was green.
5. **Check.** CI runs the build, tests, ktlint, detekt and Konsist. The Review workflow posts a review against the ticket and the standards.
6. **Decide.** You read the review, ask for changes by commenting `@claude <request>` on the PR if needed, and merge. The ticket closes and the card moves to **Done**.
7. **Next.** Label the next ticket.

For a new application, start with `/kotlin-api-factory:new-api` (Ktor or Spring Boot) or `/android-factory:new-android-app` (Android), then `/factory-core:onboard-repo`, then step 1.
