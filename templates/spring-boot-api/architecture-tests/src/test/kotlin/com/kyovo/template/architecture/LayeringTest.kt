package com.kyovo.template.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.architecture.KoArchitectureCreator.assertArchitecture
import com.lemonappdev.konsist.api.architecture.Layer
import org.junit.jupiter.api.Test

class LayeringTest {
    private val frameworkPackages = listOf("io.ktor", "org.springframework", "kotlinx.serialization", "tools.jackson")

    @Test
    fun `when inspecting the production code then each layer depends only on the layers inside it`() {
        // Given
        val domain = Layer("Domain", "com.kyovo.template.domain..")
        val application = Layer("Application", "com.kyovo.template.application..")
        val infrastructure = Layer("Infrastructure", "com.kyovo.template.infrastructure..")
        val app = Layer("App", "com.kyovo.template.app..")

        // When
        val productionCode = Konsist.scopeFromProduction()

        // Then
        productionCode.assertArchitecture {
            domain.dependsOnNothing()
            application.dependsOn(domain)
            infrastructure.dependsOn(application, domain)
            app.dependsOn(infrastructure, application, domain)
        }
    }

    @Test
    fun `when inspecting the domain then it imports no framework`() {
        // When
        val domainFiles = Konsist.scopeFromProduction().files.filter { it.packagee?.name?.startsWith("com.kyovo.template.domain") == true }

        // Then
        domainFiles.forEach { file ->
            val frameworkImports = file.imports.filter { import -> frameworkPackages.any { import.name.startsWith(it) } }
            assert(frameworkImports.isEmpty()) { "${file.path} imports a framework: ${frameworkImports.map { it.name }}" }
        }
    }
}
