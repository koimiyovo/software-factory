---
name: new-android-app
description: Scaffold a new Android app from the software factory template (Jetpack Compose, Gradle, Java 25, DDD hexagonal modules, Hilt, Robolectric, Konsist, Android Lint, ktlint with the Compose rules, detekt, CI, agent and review workflows). Use when the user wants to start a new Android app.
disable-model-invocation: true
---

# New Android app

## Ask

1. The project name (kebab-case, used for the folder and the Gradle root project, for example `pantry`).
2. The package, which is also the application id (for example `com.kyovo.pantry`). It cannot change once the app is published.
3. The app title shown under the launcher icon (for example `Garde-manger`).
4. The `minSdk` (default 30, Android 11).
5. Where to create it (default: a sibling folder of the current directory).

## Scaffold

1. Find the factory copy: `${CLAUDE_PLUGIN_ROOT}/../..` if `${CLAUDE_PLUGIN_ROOT}/../../templates/android-app` exists; otherwise `git clone --depth 1 https://github.com/koimiyovo/software-factory /tmp/software-factory` and use `/tmp/software-factory`.
2. Run `<factory>/plugins/android-factory/scripts/scaffold-android-app.sh <target> <project-name> <package> "<app title>" <min-sdk>`. It copies the template with its hidden files, moves the sources to the package, renames the `Application` class after the title, and sets the app name, the root project name and the `minSdk`.
3. `git init -b main`, then bring every version to its latest stable release, so Dependabot has nothing to report on day one:
   - `<factory>/plugins/factory-core/scripts/refresh-action-versions.sh <project>`: each `uses: owner/action@vN` of the workflows to the action's latest major tag;
   - `<factory>/plugins/android-factory/scripts/refresh-gradle-versions.sh <project>`: each version of `gradle/libs.versions.toml` (AGP, Kotlin, Compose BOM, Hilt…) to its latest stable release, and the Gradle wrapper. The Compose rules stay on 0.4.x, the last line compatible with ktlint 1 and detekt 1.
   Set `compileSdk` (its `release(...)` and `minorApiLevel`) and `targetSdk` (in `main`, `infrastructure-ui`, `infrastructure-system`) to the latest stable API level if a newer one is out: `checkDebugAarMetadata` fails when a library needs a newer one.
4. Check the Android SDK: `ANDROID_HOME` set, or `sdk.dir=...` in `local.properties` (never committed). On macOS, Android Studio installs it in `~/Library/Android/sdk`.
5. Run `./gradlew check` with Java 25: it must pass, and it installs the git hooks (`core.hooksPath=.githooks`). If it fails because of an updated version, fix the code when the fix is small; otherwise put that one version back to the template's and tell the user which update was left out and why.
6. Tell the user to install the plugins in the new project, from its root (after accepting the trust dialog once): `claude plugin install mattpocock-skills@mattpocock --scope project`, `claude plugin install factory-core@software-factory --scope project`, `claude plugin install kotlin-core@software-factory --scope project` and `claude plugin install android-factory@software-factory --scope project`.
7. Commit, and tell the user to create the GitHub repository and push.

## Then, on the GitHub repository

Hand over to the onboard-repo skill for the labels, secrets and board steps. To see the app, use the run-on-emulator skill.
