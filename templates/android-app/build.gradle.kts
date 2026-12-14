plugins {
    base
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.dependency.check)
}

dependencyCheck {
    failBuildOnCVSS = 7.0f
    nvd.apiKey = providers.environmentVariable("NVD_API_KEY").orNull
}

val ktlint = configurations.create("ktlint") { isTransitive = false }
val detekt = configurations.create("detekt") { isTransitive = false }
val ktlintRules = configurations.create("ktlintRules") { isTransitive = false }
val ktlintRulesSupport = configurations.create("ktlintRulesSupport") { isTransitive = false }

dependencies {
    ktlint(variantOf(libs.ktlint.cli) { classifier("all") })
    detekt(variantOf(libs.detekt.cli) { classifier("all") })
    ktlintRules(libs.compose.rules.ktlint)
    ktlintRulesSupport(libs.compose.rules.common.ktlint)
}

val kotlinSources = fileTree(rootDir) {
    include("**/src/**/*.kt", "**/*.gradle.kts")
    exclude("**/build/**", ".gradle/**")
}

val lintTools = tasks.register<Sync>("lintTools") {
    description = "Copies the ktlint and detekt command line tools, with the Compose rules for ktlint, for the pre-commit hook."
    from(ktlint) { rename { "ktlint-cli-all.jar" } }
    from(detekt) { rename { "detekt-cli-all.jar" } }
    from(ktlintRules) { rename { "compose-rules-ktlint.jar" } }
    from(ktlintRulesSupport) { rename { "compose-rules-common-ktlint.jar" } }
    into(layout.buildDirectory.dir("lint-tools"))
}

val ktlintCheck = tasks.register<JavaExec>("ktlintCheck") {
    group = "verification"
    description = "Checks the Kotlin style with ktlint and the Compose rules."
    classpath = ktlint + ktlintRulesSupport
    mainClass.set("com.pinterest.ktlint.Main")
    jvmArgs("--sun-misc-unsafe-memory-access=allow")
    args("--relative")
    args("-R", ktlintRules.singleFile.path)
    args(kotlinSources.files.map { it.relativeTo(rootDir).path })
}

val ktlintFormat = tasks.register<JavaExec>("ktlintFormat") {
    group = "formatting"
    description = "Fixes the Kotlin style with ktlint."
    classpath = ktlint + ktlintRulesSupport
    mainClass.set("com.pinterest.ktlint.Main")
    jvmArgs("--sun-misc-unsafe-memory-access=allow")
    args("--relative", "--format")
    args("-R", ktlintRules.singleFile.path)
    args(kotlinSources.files.map { it.relativeTo(rootDir).path })
}

val detektCheck = tasks.register<JavaExec>("detektCheck") {
    group = "verification"
    description = "Runs detekt with the factory configuration."
    classpath = detekt
    mainClass.set("io.gitlab.arturbosch.detekt.cli.Main")
    jvmArgs("--sun-misc-unsafe-memory-access=allow")
    args("--input", kotlinSources.files.joinToString(","))
    args("--config", "config/detekt.yml", "--build-upon-default-config")
}

val installGitHooks = tasks.register<Exec>("installGitHooks") {
    description = "Points git to the hooks of .githooks (commit prefix, style)."
    onlyIf { rootDir.resolve(".git").exists() }
    commandLine("git", "config", "core.hooksPath", ".githooks")
}

tasks.check {
    dependsOn(installGitHooks)
}
