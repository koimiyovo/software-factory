package com.kyovo.template.app

import com.kyovo.template.application.CheckHealth
import com.kyovo.template.application.port.HealthProbe
import com.kyovo.template.domain.HealthStatus
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.testApplication
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class ApiStatusRouteTest {
    @Test
    fun `given a healthy service when calling the versioned status then it answers ok with status up`() {
        testApplication {
            // Given
            application { configure(Dependencies(CheckHealth(HealthProbe { HealthStatus.UP }))) }

            // When
            val response = client.get("/api/v1/status")

            // Then
            assertThat(response.status).isEqualTo(HttpStatusCode.OK)
            assertThat(response.bodyAsText()).isEqualTo("""{"status":"UP"}""")
        }
    }
}
