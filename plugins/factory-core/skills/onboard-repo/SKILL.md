---
name: onboard-repo
description: Connect a repository to the software factory (issue tracker setup, labels, agent and review workflows, secrets, board). Use when the user wants a new or existing repository to use the factory flow.
disable-model-invocation: true
---

# Onboard a repository

## Before anything

Check that the GitHub CLI is installed and signed in (`gh auth status`). If not, stop and tell the user to run `brew install gh` then `gh auth login`: the setup, to-spec and to-tickets skills all go through `gh`.

## Done by you

1. `/mattpocock-skills:setup-matt-pocock-skills` can only be started by the user: ask them to type it, choose **GitHub** as the tracker and the default triage labels (`needs-triage`, `needs-info`, `ready-for-agent`, `ready-for-human`, `wontfix`).
2. Create the factory trigger label: `gh label create agent:implement --color 5319E7 --description "Starts the Agent workflow on this ticket (added by a human only)"`. Explain to the user that `ready-for-agent` only means "ready" and starts nothing, while `agent:implement` starts the agent.
3. If the repository was not created from a factory template, copy from the stack plugin's template (kotlin-api-factory: see its new-api skill for where to find it; android-factory: its new-android-app skill): `.github/workflows/agent.yml`, `.github/workflows/review.yml`, `.github/workflows/claude.yml`, `.github/scripts/` (ticket report, commit prefix check), `.github/dependabot.yml`, `.claude/settings.json`, the `.githooks/` hooks (pre-commit, prepare-commit-msg, commit-msg) with the `git-hooks` profile of the template's parent `pom.xml` or the `installGitHooks` task of the Android template's root `build.gradle.kts` (or `git config core.hooksPath .githooks`), and the template's `.editorconfig`. Add a CI workflow matching the project's build if it has none, and the Konsist `architecture-tests` if it is a Kotlin project.
4. Commit these on a branch and open a pull request.

## Done by the user (tell them, with these exact steps)

1. Install the Claude GitHub App on the repository: in Claude Code, run `/install-github-app`, or go to https://github.com/apps/claude.
2. Run `claude setup-token` on their machine and save the token as the repository secret `CLAUDE_CODE_OAUTH_TOKEN` (Settings > Secrets and variables > Actions).
3. Add the secret `FACTORY_MARKETPLACE_URL` with `https://x-access-token:<token>@github.com/koimiyovo/software-factory.git`, where `<token>` is a fine-grained personal access token with read-only **Contents** access to `software-factory` only. Not needed if `software-factory` is public: then the value is `https://github.com/koimiyovo/software-factory.git`.
4. Optional: add `NVD_API_KEY` (free, from https://nvd.nist.gov/developers/request-an-api-key) to speed up the weekly dependency check.
5. Add the repository to the **Factory** GitHub Project board (columns Backlog, Ready, Agent, Review, Done) and turn on its built-in workflows "Item added to project" → Backlog, "Pull request merged" → Done, "Item closed" → Done.
