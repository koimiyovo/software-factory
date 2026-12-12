package com.kyovo.template.app

import com.kyovo.template.app.http.technicalPaths
import com.kyovo.template.app.http.versionedApiPath
import com.kyovo.template.application.CheckHealth
import com.kyovo.template.application.port.HealthProbe
import com.kyovo.template.domain.HealthStatus
import io.ktor.server.application.plugin
import io.ktor.server.routing.RoutingNode
import io.ktor.server.routing.RoutingRoot
import io.ktor.server.routing.getAllRoutes
import io.ktor.server.testing.testApplication
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class RoutesVersioningTest {
    @Test
    fun `given the configured application when listing its routes then every business route is under a versioned api path`() {
        testApplication {
            // Given
            var routes: List<RoutingNode> = emptyList()
            application {
                configure(Dependencies(CheckHealth(HealthProbe { HealthStatus.UP })))
                routes = plugin(RoutingRoot).getAllRoutes()
            }
            startApplication()

            // When
            val businessPaths = routes.map { pathOf(it) }.filterNot { it in technicalPaths }

            // Then
            assertThat(businessPaths).isNotEmpty.allMatch { versionedApiPath.matches(it) }
        }
    }

    private fun pathOf(route: RoutingNode): String {
        return route.toString().substringBefore("/(")
    }
}
