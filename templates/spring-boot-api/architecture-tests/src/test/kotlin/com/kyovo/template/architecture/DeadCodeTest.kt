package com.kyovo.template.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.provider.KoAnnotationProvider
import com.lemonappdev.konsist.api.provider.KoNameProvider
import com.lemonappdev.konsist.api.verify.assertTrue
import org.junit.jupiter.api.Test

class DeadCodeTest {
    private val productionCode = Konsist.scopeFromProduction()

    @Test
    fun `when inspecting the production types then each one is used by other production code`() {
        // When
        val types = productionCode.classes() + productionCode.interfaces() + productionCode.objects().filterNot { it.hasCompanionModifier }

        // Then
        types.filterNot { isFrameworkEntryPoint(it) }.assertTrue(
            additionalMessage = "Rule dead-code: delete the type, or use it from production code (tests alone do not count).",
        ) { isUsedElsewhere(it) }
    }

    @Test
    fun `when inspecting the production top level functions then each one is called by other production code`() {
        // When
        val topLevelFunctions = productionCode.functions().filter { it.isTopLevel && it.name != ENTRY_POINT }

        // Then
        topLevelFunctions.assertTrue(
            additionalMessage = "Rule dead-code: delete the function, or call it from production code (tests alone do not count).",
        ) { isUsedElsewhere(it) }
    }

    private fun isFrameworkEntryPoint(declaration: KoAnnotationProvider): Boolean {
        return FRAMEWORK_ENTRY_POINTS.any { declaration.hasAnnotationWithName(it) }
    }

    private fun isUsedElsewhere(declaration: KoNameProvider): Boolean {
        val usage = Regex("\\b${Regex.escape(declaration.name)}\\b")
        val occurrences = productionCode.files.sumOf { usage.findAll(it.text).count() }
        return occurrences > 1
    }

    private companion object {
        const val ENTRY_POINT = "main"
        val FRAMEWORK_ENTRY_POINTS = listOf(
            "SpringBootApplication",
            "RestController",
            "RestControllerAdvice",
            "Configuration",
        )
    }
}
