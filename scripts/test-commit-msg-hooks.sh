#!/usr/bin/env bash
set -euo pipefail

root="$(cd "$(dirname "$0")/.." && pwd)"
failures=0

expect() {
    local description="$1" expected="$2" actual="$3"
    if [[ "$expected" == "$actual" ]]; then
        echo "ok   - $description"
    else
        echo "FAIL - $description: expected \"$expected\", got \"$actual\""
        failures=$((failures + 1))
    fi
}

for template in ktor-api spring-boot-api android-app; do
    repo="$(mktemp -d)"
    git -C "$repo" init -q -b main
    git -C "$repo" config user.email test@example.com
    git -C "$repo" config user.name test
    git -C "$repo" config core.hooksPath "$root/templates/$template/.githooks"
    git -C "$repo" switch -q -c feature/42-create-ticket

    git -C "$repo" commit -q --allow-empty -m "Add the ticket"
    expect "$template: prefixes a plain message" "[feature/42-create-ticket] Add the ticket" "$(git -C "$repo" log -1 --format=%s)"

    git -C "$repo" commit -q --allow-empty -m "[feature/42-create-ticket] Keep the prefix"
    expect "$template: keeps an existing prefix" "[feature/42-create-ticket] Keep the prefix" "$(git -C "$repo" log -1 --format=%s)"

    git -C "$repo" commit -q --allow-empty -m "Title" -m "Body"
    expect "$template: prefixes only the subject" "[feature/42-create-ticket] Title" "$(git -C "$repo" log -1 --format=%s)"

    message="$(mktemp)"
    printf 'no prefix\n' > "$message"
    if (cd "$repo" && "$root/templates/$template/.githooks/commit-msg" "$message" >/dev/null); then
        verdict="accepted"
    else
        verdict="rejected"
    fi
    expect "$template: commit-msg rejects a message without the prefix" "rejected" "$verdict"

    rm -rf "$repo" "$message"
done

if [[ "$failures" -ne 0 ]]; then
    echo "$failures check(s) failed"
    exit 1
fi
echo "All commit message hook checks passed"
