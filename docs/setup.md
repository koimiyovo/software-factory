# One-time setup

## 1. On your Mac

0. Install and sign in to the GitHub CLI: `brew install gh` then `gh auth login`. The spec and ticket skills publish to GitHub through it.
1. Nothing to install globally: the plugins are enabled per project (see the README).
2. In each factory project, install the plugins with `--scope project` (see the README), then check that `/factory-core:`, `/kotlin-core:`, `/kotlin-api-factory:` and `/mattpocock-skills:` skills are listed (and `/angular-factory:` in a project with a frontend; in an Android app, `/android-factory:` instead of `/kotlin-api-factory:`).

## 2. The Factory board

1. On GitHub, create a user-level Project named **Factory** (Projects > New project > Board).
2. Rename the Status options to: **Backlog**, **Ready**, **Agent**, **Review**, **Done**.
3. In the project's Workflows, turn on:
   - "Item added to project": set Status to Backlog.
   - "Auto-add to project": filter `is:issue,pr is:open` for each factory repository.
   - "Pull request linked to issue": set Status to Review (the agent's PR body says `Closes #N`, so its issue moves to Review when the PR opens).
   - "Pull request merged" and "Item closed": set Status to Done.

Moving a card to **Agent** is a visual marker only: GitHub Actions cannot react to board moves. The trigger is the `agent:implement` label, which only you add. `ready-for-agent`, which the spec and ticket skills set on their own, only marks a ticket as ready and starts nothing.

## 3. Per repository

Run `/factory-core:onboard-repo` in the repository, then follow the steps it gives you:

1. Install the Claude GitHub App on the repository (`/install-github-app` in Claude Code).
2. `claude setup-token` and store the token as the secret `CLAUDE_CODE_OAUTH_TOKEN`. Agent runs and reviews use your Claude subscription quota.
3. Store the secret `FACTORY_MARKETPLACE_URL` so the agent can install the plugin in CI:
   - `software-factory` private: `https://x-access-token:<token>@github.com/koimiyovo/software-factory.git`, with a fine-grained token that has read-only Contents access to this repository only.
   - `software-factory` public: `https://github.com/koimiyovo/software-factory.git`.
4. Optional: `NVD_API_KEY` for the weekly OWASP dependency check.
5. With a frontend (`/angular-factory:new-frontend`): nothing more to store. The weekly `Angular update` workflow uses the same `CLAUDE_CODE_OAUTH_TOKEN`, and only spends quota when a new stable Angular is out; run it by hand from the Actions tab with "Run workflow".

## 4. Limits to know

- One ticket at a time: the Agent workflow runs in a single concurrency group. If you label several issues at once, GitHub keeps only the latest pending run, so label the next one after the previous PR is open.
- Size tickets for one small pull request, about an hour of agent work, so a run fits in the subscription usage window.
- GitHub Actions minutes: unlimited on public repositories, 2,000 free minutes per month on private ones.
