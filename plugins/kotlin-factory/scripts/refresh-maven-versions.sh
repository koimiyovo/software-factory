#!/usr/bin/env bash
set -euo pipefail

project_root="$(cd "${1:?Usage: refresh-maven-versions.sh <project-root>}" && pwd)"
versions_plugin="org.codehaus.mojo:versions-maven-plugin:2.26.0"
pre_releases='(?i).*[-.](alpha|beta|rc|cr|m|milestone|preview|ea|dev|snapshot)[-.]?[0-9]*.*'

cd "$project_root"
echo "refresh-maven-versions: every version property of the poms to its latest stable release"
./mvnw -q -B -ntp "$versions_plugin:update-properties" -DgenerateBackupPoms=false "-Dmaven.version.ignore=$pre_releases"
git diff --stat -- '*pom.xml' 2>/dev/null || true
