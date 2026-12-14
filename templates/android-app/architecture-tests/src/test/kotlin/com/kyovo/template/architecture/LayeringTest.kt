package com.kyovo.template.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.architecture.KoArchitectureCreator.assertArchitecture
import com.lemonappdev.konsist.api.architecture.Layer
import com.lemonappdev.konsist.api.verify.assertFalse
import com.lemonappdev.konsist.api.verify.assertTrue
import org.junit.jupiter.api.Test

class LayeringTest {
    private val productionCode = Konsist.scopeFromProduction()

    @Test
    fun `when inspecting the production code then each module depends only on the modules it is allowed to see`() {
        // Given
        val domain = Layer("Domain", "$BASE_PACKAGE.domain..")
        val application = Layer("Application", "$BASE_PACKAGE.application..")
        val infrastructure = Layer("Infrastructure", "$BASE_PACKAGE.infrastructure..")
        val main = Layer("Main", "$BASE_PACKAGE.main..")

        // Then
        productionCode.assertArchitecture {
            domain.dependsOnNothing()
            application.dependsOn(domain)
            infrastructure.dependsOn(domain)
            main.dependsOn(infrastructure, application, domain)
        }
    }

    @Test
    fun `when inspecting an infrastructure module then it imports no other infrastructure module`() {
        // When
        val infrastructureFiles = productionCode.files.filter { it.packagee?.name?.startsWith("$BASE_PACKAGE.infrastructure.") == true }

        // Then
        infrastructureFiles.assertFalse(
            additionalMessage = "Rule architecture-boundaries: an infrastructure-* module depends on domain only.",
        ) { file ->
            val ownModule = file.packagee?.name.orEmpty().split(".").take(INFRASTRUCTURE_MODULE_DEPTH).joinToString(".")
            file.imports.any { it.name.startsWith("$BASE_PACKAGE.infrastructure.") && !it.name.startsWith("$ownModule.") }
        }
    }

    @Test
    fun `when inspecting the domain and the application then they import only Kotlin, the coroutines and their own code`() {
        // When
        val innerFiles = productionCode.files.filter { file ->
            val packageName = file.packagee?.name.orEmpty()
            packageName.startsWith("$BASE_PACKAGE.domain") || packageName.startsWith("$BASE_PACKAGE.application")
        }

        // Then
        innerFiles.assertFalse(
            additionalMessage = "Rule architecture-boundaries: domain and application import no framework (kotlinx.coroutines is allowed).",
        ) { file ->
            file.imports.any { import -> allowedInnerImports.none { import.name.startsWith(it) } }
        }
    }

    @Test
    fun `when inspecting the production code then only main and the ui and system adapters use Hilt`() {
        // When
        val filesUsingHilt = productionCode.files.filter { file ->
            file.imports.any { import -> hiltPackages.any { import.name.startsWith(it) } }
        }

        // Then
        filesUsingHilt.assertTrue(
            additionalMessage = "Rule android-architecture: Hilt is allowed only in main, infrastructure-ui and infrastructure-system.",
        ) { file ->
            val packageName = file.packagee?.name.orEmpty()
            modulesAllowedToUseHilt.any { packageName == it || packageName.startsWith("$it.") }
        }
    }

    private companion object {
        const val BASE_PACKAGE = "com.kyovo.template"
        const val INFRASTRUCTURE_MODULE_DEPTH = 5
        val allowedInnerImports = listOf("$BASE_PACKAGE.", "kotlin.", "kotlinx.coroutines.", "java.")
        val hiltPackages = listOf("dagger.", "javax.inject.")
        val modulesAllowedToUseHilt =
            listOf("$BASE_PACKAGE.main", "$BASE_PACKAGE.infrastructure.ui", "$BASE_PACKAGE.infrastructure.system")
    }
}
