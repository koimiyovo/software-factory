package com.kyovo.template.infrastructure.api

import com.kyovo.template.domain.model.health.HealthStatus
import com.kyovo.template.domain.port.primary.CheckHealthUseCase
import io.ktor.server.application.plugin
import io.ktor.server.routing.HttpMethodRouteSelector
import io.ktor.server.routing.RoutingNode
import io.ktor.server.routing.RoutingRoot
import io.ktor.server.routing.getAllRoutes
import io.ktor.server.testing.testApplication
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class OpenApiCoverageTest {
    @Test
    fun `given the configured application when comparing its routes with openapi yaml then both list the same operations`() {
        testApplication {
            // Given
            var routes: List<RoutingNode> = emptyList()
            application {
                configureApi(ApiDependencies(CheckHealthUseCase { HealthStatus.UP }))
                routes = plugin(RoutingRoot).getAllRoutes()
            }
            startApplication()

            // When
            val implementedOperations = routes.map { operationOf(it) }.toSet()

            // Then
            assertThat(implementedOperations)
                .withFailMessage {
                    "Skill rest-api-design: routes $implementedOperations, openapi.yaml ${OpenApiContract().documentedOperations()}"
                }
                .isEqualTo(OpenApiContract().documentedOperations())
        }
    }

    private fun operationOf(route: RoutingNode): String {
        val method = (route.selector as HttpMethodRouteSelector).method.value
        return "$method ${route.toString().substringBefore("/(")}"
    }
}
