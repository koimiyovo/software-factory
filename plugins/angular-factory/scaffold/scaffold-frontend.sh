#!/usr/bin/env bash
set -euo pipefail

usage="Usage: scaffold-frontend.sh <project-root> <neutral|material|tailwind>"
project_root="$(cd "${1:?$usage}" && pwd)"
ui="${2:?$usage}"
scaffold_dir="$(cd "$(dirname "$0")" && pwd)"
frontend="$project_root/frontend"
frontend_plugin_version="2.0.2"
help_plugin="org.apache.maven.plugins:maven-help-plugin:3.6.0"

main() {
    check_preconditions
    write_maven_module
    install_node
    create_angular_workspace
    add_factory_tooling
    apply_ui_option
    update_npm_packages
    format_sources
    wire_project_files
    echo "scaffold-frontend: done. Run ./mvnw verify from $project_root."
}

check_preconditions() {
    case "$ui" in
        neutral | material | tailwind) ;;
        *) fail "unknown UI option \"$ui\". $usage" ;;
    esac
    [[ -f "$project_root/pom.xml" && -x "$project_root/mvnw" ]] || fail "$project_root is not a factory Maven project (no pom.xml or mvnw)"
    [[ -f "$project_root/infrastructure-api/src/main/resources/openapi.yaml" ]] || fail "no infrastructure-api/src/main/resources/openapi.yaml: the frontend types come from it"
    [[ ! -e "$frontend" ]] || fail "$frontend already exists"
}

write_maven_module() {
    local node_version parent_group_id parent_artifact_id parent_version
    node_version="$(latest_node_lts)"
    parent_group_id="$(maven_expression project.groupId)"
    parent_artifact_id="$(maven_expression project.artifactId)"
    parent_version="$(maven_expression project.version)"
    step "Maven module frontend (frontend-maven-plugin $frontend_plugin_version, Node $node_version)"
    mkdir -p "$frontend"
    sed -e "s|@PARENT_GROUP_ID@|$parent_group_id|" \
        -e "s|@PARENT_ARTIFACT_ID@|$parent_artifact_id|" \
        -e "s|@PARENT_VERSION@|$parent_version|" \
        -e "s|@FRONTEND_PLUGIN_VERSION@|$frontend_plugin_version|" \
        -e "s|@NODE_VERSION@|$node_version|" \
        "$scaffold_dir/maven/pom.xml.template" >"$frontend/pom.xml"
    perl -0pi -e 's|^( *)<module>main</module>|$1<module>frontend</module>\n$1<module>main</module>|m' "$project_root/pom.xml"
    grep -q '<module>frontend</module>' "$project_root/pom.xml" || fail "could not add <module>frontend</module> to the root pom.xml"
}

install_node() {
    step "Node and npm, downloaded by Maven into frontend/node"
    (cd "$project_root" && ./mvnw -q -B -ntp -pl frontend "com.github.eirslett:frontend-maven-plugin:$frontend_plugin_version:install-node-and-npm@install-node-and-npm")
    export PATH="$frontend/node:$PATH"
}

create_angular_workspace() {
    step "Angular workspace from @angular/cli@latest"
    local workspace project_name
    project_name="$(maven_expression project.artifactId)"
    workspace="$(mktemp -d)"
    (cd "$workspace" && npm exec --yes -- @angular/cli@latest new "$project_name" \
        --directory=app --defaults --interactive=false --style=scss --routing --ssr=false \
        --skip-git --package-manager=npm --ai-config=none)
    cp -R "$workspace/app/." "$frontend/"
    rm -rf "$workspace"
}

add_factory_tooling() {
    step "ESLint, boundaries, Knip, OpenAPI types, Testing Library, Playwright with axe-core, lint-staged"
    cd "$frontend"
    npx --no-install ng add angular-eslint --skip-confirmation
    npm install --save-dev --no-audit --no-fund \
        eslint-plugin-boundaries eslint-import-resolver-typescript eslint-config-prettier \
        knip @hey-api/openapi-ts @testing-library/angular @testing-library/dom lint-staged \
        @playwright/test @axe-core/playwright
    npm uninstall --no-audit --no-fund @angular/forms
    node "$scaffold_dir/apply-overlay.mjs" "$frontend"
}

apply_ui_option() {
    cd "$frontend"
    case "$ui" in
        neutral) step "UI: neutral (plain SCSS)" ;;
        material)
            step "UI: Angular Material"
            npx --no-install ng add @angular/material --skip-confirmation --defaults
            ignore_in_knip @angular/material @angular/cdk @angular/forms
            ;;
        tailwind)
            step "UI: Tailwind CSS"
            npx --no-install ng add tailwindcss --skip-confirmation
            ;;
    esac
}

ignore_in_knip() {
    node -e '
        const fs = require("node:fs");
        const knip = JSON.parse(fs.readFileSync("knip.json", "utf8"));
        knip.ignoreDependencies = [...knip.ignoreDependencies, ...process.argv.slice(1)];
        fs.writeFileSync("knip.json", JSON.stringify(knip, null, 2) + "\n");
    ' "$@"
}

update_npm_packages() {
    step "npm packages to their latest stable versions (npm-check-updates, peer-compatible)"
    cd "$frontend"
    npx --yes npm-check-updates@latest --upgrade --target latest --peer --dep prod,dev --reject typescript
    npm install --no-audit --no-fund
}

format_sources() {
    step "Prettier"
    cd "$frontend"
    npx --no-install prettier --write . >/dev/null
}

wire_project_files() {
    step "pre-commit hook, Dependabot, weekly Angular update workflow"
    cp "$scaffold_dir/project/pre-commit-frontend" "$project_root/.githooks/pre-commit-frontend"
    chmod +x "$project_root/.githooks/pre-commit-frontend"
    mkdir -p "$project_root/.github/workflows"
    cp "$scaffold_dir/project/angular-update.yml" "$project_root/.github/workflows/angular-update.yml"
    "$(factory_core_script refresh-action-versions.sh)" "$project_root/.github/workflows/angular-update.yml"
    if [[ -f "$project_root/.github/dependabot.yml" ]] && ! grep -q 'directory: /frontend' "$project_root/.github/dependabot.yml"; then
        cat "$scaffold_dir/project/dependabot-npm.yml" >>"$project_root/.github/dependabot.yml"
    fi
    enable_angular_factory_plugin
}

enable_angular_factory_plugin() {
    step "angular-factory plugin in the project settings and the agent workflows"
    local settings="$project_root/.claude/settings.json"
    if [[ -f "$settings" ]] && ! grep -q 'angular-factory@software-factory' "$settings"; then
        perl -0pi -e 's|^( *)"kotlin-api-factory\@software-factory": true|$1"kotlin-api-factory\@software-factory": true,\n$1"angular-factory\@software-factory": true|m' "$settings"
    fi
    local workflow
    for workflow in agent claude review; do
        local file="$project_root/.github/workflows/$workflow.yml"
        if [[ -f "$file" ]] && ! grep -q 'angular-factory@software-factory' "$file"; then
            perl -0pi -e 's|^( *)kotlin-api-factory\@software-factory$|$1kotlin-api-factory\@software-factory\n$1angular-factory\@software-factory|m' "$file"
        fi
    done
}

factory_core_script() {
    local script
    script="$(find "$scaffold_dir/../.." "$scaffold_dir/../../.." -maxdepth 4 -path '*factory-core*/scripts/*' -name "$1" 2>/dev/null | head -n 1)"
    [[ -n "$script" ]] || fail "factory-core script $1 not found next to the angular-factory plugin"
    echo "$script"
}

latest_node_lts() {
    local index version
    index="$(curl -fsSL https://nodejs.org/dist/index.json)" || fail "could not download the Node release index from nodejs.org"
    version="$(grep -m1 '"lts":"' <<<"$index" | sed -E 's/.*"version":"(v[^"]+)".*/\1/')"
    [[ "$version" =~ ^v[0-9]+\.[0-9]+\.[0-9]+$ ]] || fail "could not read the latest Node LTS from nodejs.org"
    echo "$version"
}

maven_expression() {
    local value
    value="$(cd "$project_root" && ./mvnw -q -B -ntp -N "$help_plugin:evaluate" -Dexpression="$1" -DforceStdout)" ||
        fail "Maven could not evaluate $1: $value"
    [[ "$value" =~ ^[A-Za-z0-9._-]+$ ]] || fail "Maven returned an unexpected value for $1: $value"
    echo "$value"
}

step() {
    echo
    echo "scaffold-frontend: $1"
}

fail() {
    echo "scaffold-frontend: $1" >&2
    exit 1
}

main
