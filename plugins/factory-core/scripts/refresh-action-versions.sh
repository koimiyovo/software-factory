#!/usr/bin/env bash
set -euo pipefail

usage="Usage: refresh-action-versions.sh <workflow file or directory>..."
[[ $# -gt 0 ]] || { echo "$usage" >&2; exit 1; }

main() {
    local file
    while IFS= read -r file; do
        refresh_file "$file"
    done < <(workflow_files "$@")
}

workflow_files() {
    local target
    for target in "$@"; do
        if [[ -d "$target" ]]; then
            find "$target" -path '*/.github/workflows/*' \( -name '*.yml' -o -name '*.yaml' \) -type f
        else
            echo "$target"
        fi
    done | sort -u
}

refresh_file() {
    local file="$1" action current latest
    while IFS= read -r action; do
        current="${action##*@}"
        latest="$(latest_major "${action%@*}")"
        if [[ -n "$latest" && "$latest" != "$current" ]]; then
            echo "refresh-action-versions: ${action%@*} $current -> $latest in $file"
            ACTION="$action" REPLACEMENT="${action%@*}@${latest}" perl -pi -e 's{\Q$ENV{ACTION}\E(?=\s|$)}{$ENV{REPLACEMENT}}g' "$file"
        fi
    done < <(grep -oE 'uses: *[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+@v[0-9]+' "$file" | sed -E 's/uses: *//' | sort -u)
}

latest_major() {
    git ls-remote --tags "https://github.com/$1.git" 2>/dev/null \
        | grep -oE 'refs/tags/v[0-9]+$' \
        | sed 's#refs/tags/##' \
        | sort -V \
        | tail -1
}

main "$@"
