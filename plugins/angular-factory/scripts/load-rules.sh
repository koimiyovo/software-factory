#!/usr/bin/env bash
set -euo pipefail

rules_dir="$(cd "$(dirname "$0")/../rules" && pwd)"

echo "# Angular rules (angular-factory plugin)"
echo
echo "These rules apply to the TypeScript and HTML code under frontend/. ESLint, Knip and the TypeScript compiler check them in ./mvnw verify; ESLint and Prettier also run on staged files in the pre-commit hook."
for rule in "$rules_dir"/*.md; do
    echo
    cat "$rule"
done
