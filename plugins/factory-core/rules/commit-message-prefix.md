# Commit message prefix

Every commit message starts with the current branch name in square brackets, then a space and the description: `[feature/42-create-ticket] Reject a blank ticket title`.

- The `prepare-commit-msg` hook adds the prefix when it is missing, so `git commit -m "Reject a blank ticket title"` is enough. The `commit-msg` hook refuses a message whose first line does not start with `[<branch>] ` followed by a description.
- Merge, revert, `fixup!` and `squash!` commits, and commits on a detached HEAD (during a rebase), are exempt. So are the pull requests Dependabot opens (`dependabot/*` branches): it cannot put the branch name in its messages.
- The hooks live in `.githooks/`, installed by `./mvnw verify` (`core.hooksPath=.githooks`). Never bypass them with `--no-verify`.
- The agent workflows set `core.hooksPath` before Claude starts, so the agent's commits go through the same hooks. CI checks every commit of a pull request as a backstop: a commit without the prefix must be reworded before the merge.
