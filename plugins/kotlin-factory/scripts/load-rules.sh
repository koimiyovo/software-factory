#!/usr/bin/env bash
set -euo pipefail

rules_dir="$(cd "$(dirname "$0")/../rules" && pwd)"

echo "# Software factory rules (kotlin-factory plugin)"
echo
echo "These rules apply to every change in this session. Konsist checks them in the build; ktlint and detekt check style in the pre-commit hook."
for rule in "$rules_dir"/*.md; do
    echo
    cat "$rule"
done
