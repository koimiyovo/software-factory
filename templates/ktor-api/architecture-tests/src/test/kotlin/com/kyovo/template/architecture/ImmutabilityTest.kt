package com.kyovo.template.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.verify.assertFalse
import org.junit.jupiter.api.Test

class ImmutabilityTest {
    private val productionCode = Konsist.scopeFromProduction()

    @Test
    fun `when inspecting the production properties then none is declared with var`() {
        // When
        val properties = productionCode.properties(includeNested = true)

        // Then
        properties.assertFalse(
            additionalMessage = "Rule immutability: declare properties with val; return a new instance (copy) to change state.",
        ) { it.hasVarModifier }
    }

    @Test
    fun `when inspecting the public signatures then none exposes a mutable collection`() {
        // When
        val publicProperties = productionCode.properties(includeNested = true)
            .filterNot { it.hasPrivateModifier }
        val publicFunctions = productionCode.functions(includeNested = true, includeLocal = false)
            .filterNot { it.hasPrivateModifier }

        // Then
        publicProperties.assertFalse(
            additionalMessage = "Rule immutability: expose List, Set or Map; keep mutable collections private.",
        ) { isMutableType(it.type?.text) }
        publicFunctions.assertFalse(
            additionalMessage = "Rule immutability: take and return List, Set or Map; keep mutable collections private.",
        ) { function ->
            val parameterTypes = function.parameters.map { it.type.text }
            (parameterTypes + function.returnType?.text).any { isMutableType(it) }
        }
    }

    private fun isMutableType(typeText: String?): Boolean {
        return typeText?.contains("Mutable") == true
    }
}
