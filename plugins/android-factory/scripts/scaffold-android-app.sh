#!/usr/bin/env bash
set -euo pipefail

usage="Usage: scaffold-android-app.sh <target-dir> <project-name> <package> <app-title> <min-sdk>"
target="${1:?$usage}"
project_name="${2:?$usage}"
package="${3:?$usage}"
app_title="${4:?$usage}"
min_sdk="${5:?$usage}"

factory_root="$(cd "$(dirname "$0")/../../.." && pwd)"
template="$factory_root/templates/android-app"
template_package="com.kyovo.template"

if [[ ! "$package" =~ ^[a-z][a-z0-9_]*(\.[a-z][a-z0-9_]*)+$ ]]; then
    echo "scaffold-android-app: the package must look like com.example.app (got \"$package\")" >&2
    exit 1
fi
if [[ -e "$target" ]]; then
    echo "scaffold-android-app: $target already exists" >&2
    exit 1
fi

application_class="$(echo "$app_title" | sed -E 's/[^A-Za-z0-9]+/ /g' | awk '{for (i = 1; i <= NF; i++) printf "%s", toupper(substr($i, 1, 1)) substr($i, 2)}')Application"

echo "scaffold-android-app: copying the template into $target"
mkdir -p "$target"
(cd "$template" && tar --exclude=build --exclude=.gradle --exclude=.kotlin --exclude=local.properties -cf - .) | (cd "$target" && tar -xf -)
cd "$target"

echo "scaffold-android-app: package $package, application class $application_class"
package_path="${package//.//}"
while IFS= read -r source_root; do
    old_dir="$source_root/com/kyovo/template"
    [[ -d "$old_dir" ]] || continue
    mkdir -p "$source_root/$package_path"
    tmp="$(mktemp -d)"
    mv "$old_dir"/* "$tmp"/
    mv "$tmp"/* "$source_root/$package_path"/
    rmdir "$tmp"
    find "$source_root" -type d -empty -delete
done < <(find . -type d -path '*/src/*/kotlin' -not -path './build/*')

files="$(grep -rlI --exclude-dir=.git --exclude-dir=build "$template_package\|TemplateApplication\|android-app\|>Template<\|\"Template\"" . || true)"
for file in $files; do
    perl -pi -e "s/\Q$template_package\E/$package/g; s/TemplateApplication/$application_class/g" "$file"
done
mv "$(find . -name TemplateApplication.kt)" "$(dirname "$(find . -name TemplateApplication.kt)")/$application_class.kt" 2>/dev/null || true

perl -pi -e "s/rootProject.name = \"android-app\"/rootProject.name = \"$project_name\"/" settings.gradle.kts
perl -pi -e "s|<string name=\"app_name\">Template</string>|<string name=\"app_name\">$app_title</string>|" main/src/main/res/values/strings.xml
perl -pi -e "s/onNodeWithText\(\"Template\"\)/onNodeWithText(\"$app_title\")/" "$(find main/src/test -name WiringTest.kt)"
perl -pi -e "s/WelcomeUiState\(\"Template\", /WelcomeUiState(\"$app_title\", /" "$(find infrastructure-ui/src/main -name WelcomeScreen.kt)"
for gradle_file in */build.gradle.kts; do
    perl -pi -e "s/minSdk = 30/minSdk = $min_sdk/" "$gradle_file"
done
perl -pi -e "s/^# Android app template/# $app_title/" README.md

echo "scaffold-android-app: done. Next: git init -b main, refresh-gradle-versions.sh, ./gradlew check"
