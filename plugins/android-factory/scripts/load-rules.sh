#!/usr/bin/env bash
set -euo pipefail

rules_dir="$(cd "$(dirname "$0")/../rules" && pwd)"

echo "# Android rules (android-factory plugin)"
echo
echo "These rules apply to the Android code of this project, on top of the Kotlin rules. Konsist and Android Lint check them in ./gradlew check; ktlint with the Compose rules checks style in the pre-commit hook."
for rule in "$rules_dir"/*.md; do
    echo
    cat "$rule"
done
