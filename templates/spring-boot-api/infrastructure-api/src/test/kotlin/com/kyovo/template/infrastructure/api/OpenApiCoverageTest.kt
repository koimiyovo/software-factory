package com.kyovo.template.infrastructure.api

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.web.method.HandlerMethod
import org.springframework.web.servlet.mvc.method.RequestMappingInfo
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping

@SpringBootTest
class OpenApiCoverageTest(@Autowired @Qualifier("requestMappingHandlerMapping") private val handlerMapping: RequestMappingHandlerMapping) {
    @Test
    fun `when comparing the application routes with openapi yaml then both list the same operations`() {
        // When
        val productionMappings = handlerMapping.handlerMethods.filterValues { isProductionCode(it) }.keys
        val implementedOperations = productionMappings.flatMap { operationsOf(it) }.toSet()

        // Then
        assertThat(implementedOperations)
            .withFailMessage {
                "Skill rest-api-design: routes $implementedOperations, openapi.yaml ${OpenApiContract().documentedOperations()}"
            }
            .isEqualTo(OpenApiContract().documentedOperations())
    }

    private fun isProductionCode(handler: HandlerMethod): Boolean {
        val location = handler.beanType.protectionDomain.codeSource.location.path
        return !location.contains(TEST_CLASSES)
    }

    private fun operationsOf(mapping: RequestMappingInfo): List<String> {
        val paths = mapping.patternValues.filterNot { it == ERROR_PATH }
        return paths.flatMap { path -> mapping.methodsCondition.methods.map { method -> "$method $path" } }
    }

    private companion object {
        const val ERROR_PATH = "/error"
        const val TEST_CLASSES = "test-classes"
    }
}
