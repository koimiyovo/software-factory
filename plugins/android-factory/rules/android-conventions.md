# Android conventions

How the Kotlin rules apply to an Android app, and what checks them.

- **Build**: Gradle, not Maven (the Android Gradle plugin exists only for Gradle). `./gradlew check` is the gate: unit tests, Robolectric tests, Konsist and Android Lint with warnings as errors. Versions live in `gradle/libs.versions.toml`.
- **Modules**: `main` is the Android application module and the composition root. Screens and ViewModels live in `infrastructure-ui`; Android system services (package info, clock, WorkManager workers and schedulers, notifications) in `infrastructure-system`; Room in `infrastructure-persistence`. See the `android-architecture` skill.
- **Hilt**: services carry no annotation; `main` provides them with `@Provides` functions in its Hilt modules. Hilt annotations appear only in `main`, `infrastructure-ui` (`@HiltViewModel`) and `infrastructure-system` (`@HiltWorker`). Konsist `LayeringTest`.
- **Coroutines**: `domain` and `application` import only Kotlin, `kotlinx.coroutines` and their own code. Konsist `LayeringTest`.
- **Default parameters**: the only one allowed is `modifier: Modifier = Modifier` on a `@Composable` function, as the Compose rules require. Konsist `CodingConventionsTest`.
- **Composables**: PascalCase names, `modifier` as the first optional parameter, previews `private`, no ViewModel passed down to child composables. ktlint with the Compose rules.
- **Dead code**: the classes Android or Hilt discover on their own are exempt (`@HiltAndroidApp`, `@AndroidEntryPoint`, `@Module`), and `@Preview` functions. Konsist `DeadCodeTest`.
- **Texts**: every user-visible text is a string resource (`stringResource(R.string.…)`), never a literal in a composable. Checked in review.
