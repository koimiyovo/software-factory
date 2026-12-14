#!/usr/bin/env bash
set -euo pipefail

rules_dir="$(cd "$(dirname "$0")/../rules" && pwd)"

echo "# Software factory rules (factory-core plugin)"
echo
echo "These rules apply to every change in this session, whatever the stack. The stack plugin (kotlin-core, android-factory, angular-factory) says how each one is checked."
for rule in "$rules_dir"/*.md; do
    echo
    cat "$rule"
done
