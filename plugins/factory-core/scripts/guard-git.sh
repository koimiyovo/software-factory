#!/usr/bin/env bash
set -uo pipefail

input="$(cat)"
command="$(printf '%s' "$input" | sed -n 's/.*"command"[[:space:]]*:[[:space:]]*"\(\([^"\\]\|\\.\)*\)".*/\1/p' | head -n 1)"

block() {
    echo "Blocked by the software factory: $1" >&2
    exit 2
}

[[ -z "$command" ]] && exit 0

if [[ "$command" =~ git[[:space:]]+push.*(--force|[[:space:]]-f([[:space:]]|$)|--force-with-lease) ]]; then
    block "force push is not allowed. Push a new commit instead."
fi
if [[ "$command" =~ git[[:space:]]+push.*[[:space:]:](main|master)([[:space:]]|$) ]]; then
    block "pushing to main is not allowed. Push your branch and open a pull request."
fi
if [[ "$command" =~ git[[:space:]]+reset[[:space:]]+.*--hard ]]; then
    block "git reset --hard discards work. Ask the user first."
fi
if [[ "$command" =~ git[[:space:]]+clean[[:space:]]+.*-[a-zA-Z]*f ]]; then
    block "git clean -f deletes untracked files. Ask the user first."
fi
if [[ "$command" =~ git[[:space:]]+branch[[:space:]]+.*-D ]]; then
    block "git branch -D deletes unmerged work. Use -d or ask the user."
fi
if [[ "$command" =~ git[[:space:]]+(checkout|restore)[[:space:]]+(--[[:space:]]+)?\.([[:space:]]|$) ]]; then
    block "discarding every local change is not allowed. Ask the user first."
fi
if [[ "$command" =~ git[[:space:]]+commit ]]; then
    branch="$(git branch --show-current 2>/dev/null || true)"
    if [[ "$branch" == "main" || "$branch" == "master" ]]; then
        block "committing on $branch is not allowed. Create a branch first (branch-per-change skill)."
    fi
fi
if [[ "$command" =~ (--no-verify|-DskipTests|-Dktlint.skip|-Ddetekt.skip|-Dmaven.test.skip) ]] && [[ "$command" =~ (git[[:space:]]+(commit|push)|mvnw.*(verify|install)) ]]; then
    block "skipping hooks, tests or linters is not allowed when committing or verifying."
fi

exit 0
