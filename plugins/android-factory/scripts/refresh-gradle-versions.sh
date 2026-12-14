#!/usr/bin/env bash
set -euo pipefail

project_root="$(cd "${1:?Usage: refresh-gradle-versions.sh <project-root>}" && pwd)"
catalog="$project_root/gradle/libs.versions.toml"
google="https://dl.google.com/dl/android/maven2"
central="https://repo.maven.apache.org/maven2"
portal="https://plugins.gradle.org/m2"
pre_releases='[-.](alpha|beta|rc|cr|m|milestone|preview|ea|dev|snapshot)[-.]?[0-9]*'

metadata_url() {
    case "$1" in
        agp) echo "$google/com/android/tools/build/gradle" ;;
        kotlin) echo "$central/org/jetbrains/kotlin/kotlin-gradle-plugin" ;;
        ksp) echo "$central/com/google/devtools/ksp/com.google.devtools.ksp.gradle.plugin" ;;
        hilt) echo "$central/com/google/dagger/hilt-android" ;;
        coroutines) echo "$central/org/jetbrains/kotlinx/kotlinx-coroutines-core" ;;
        compose-bom) echo "$google/androidx/compose/compose-bom" ;;
        activity) echo "$google/androidx/activity/activity-compose" ;;
        lifecycle) echo "$google/androidx/lifecycle/lifecycle-runtime-compose" ;;
        core-ktx) echo "$google/androidx/core/core-ktx" ;;
        junit) echo "$central/org/junit/junit-bom" ;;
        junit4) echo "$central/junit/junit" ;;
        assertj) echo "$central/org/assertj/assertj-core" ;;
        robolectric) echo "$central/org/robolectric/robolectric" ;;
        androidx-test-ext) echo "$google/androidx/test/ext/junit" ;;
        konsist) echo "$central/com/lemonappdev/konsist" ;;
        ktlint-cli) echo "$central/com/pinterest/ktlint/ktlint-cli" ;;
        detekt-cli) echo "$central/io/gitlab/arturbosch/detekt/detekt-cli" ;;
        dependency-check) echo "$portal/org/owasp/dependencycheck/org.owasp.dependencycheck.gradle.plugin" ;;
        *) echo "" ;;
    esac
}

latest_stable() {
    curl -fsSL "$1/maven-metadata.xml" |
        grep -oP '(?<=<version>)[^<]+' |
        grep -viE -- "$pre_releases" |
        sort -V |
        tail -n 1
}

echo "refresh-gradle-versions: every version of gradle/libs.versions.toml to its latest stable release"
while IFS= read -r key; do
    url="$(metadata_url "$key")"
    if [[ -z "$url" ]]; then
        echo "  $key: kept (pinned by the factory)"
        continue
    fi
    if ! version="$(latest_stable "$url")" || [[ -z "$version" ]]; then
        echo "  $key: kept (no stable release found)"
        continue
    fi
    perl -pi -e "s/^\Q$key\E = \"[^\"]*\"/$key = \"$version\"/" "$catalog"
    echo "  $key: $version"
done < <(sed -n '/^\[versions\]/,/^\[/p' "$catalog" | grep -oP '^[a-z0-9-]+(?= = ")')

gradle_version="$(curl -fsSL https://services.gradle.org/versions/current | grep -oP '(?<="version" : ")[^"]+')"
echo "refresh-gradle-versions: Gradle wrapper $gradle_version"
(cd "$project_root" && ./gradlew -q wrapper --gradle-version "$gradle_version" --distribution-type bin && ./gradlew -q wrapper --gradle-version "$gradle_version" --distribution-type bin)
git -C "$project_root" diff --stat -- gradle 2>/dev/null || true
