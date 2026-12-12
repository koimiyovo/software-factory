#!/usr/bin/env bash
set -uo pipefail

guard="$(cd "$(dirname "$0")" && pwd)/guard-git.sh"
workdir="$(mktemp -d)"
cd "$workdir" && git init -q -b main
failures=0

expect() {
    local expected="$1" command="$2"
    printf '{"tool_name":"Bash","tool_input":{"command":"%s"}}' "$command" | "$guard" 2>/dev/null
    local actual=$?
    if [[ "$actual" != "$expected" ]]; then
        echo "FAIL: '$command' exited $actual, expected $expected"
        failures=$((failures + 1))
    fi
}

expect 2 "git push --force origin feature/x"
expect 2 "git push origin main"
expect 2 "git reset --hard HEAD~1"
expect 2 "git clean -fd"
expect 2 "git branch -D old"
expect 2 "git checkout -- ."
expect 2 "git commit -m x"
expect 2 "./mvnw verify -DskipTests"
expect 0 "git push -u origin feature/x"
expect 0 "git branch -d old"
expect 0 "git checkout feature/x"
expect 0 "./mvnw verify"
expect 0 "ls -la"

if [[ "$failures" -gt 0 ]]; then
    exit 1
fi
echo "All guard checks passed"
