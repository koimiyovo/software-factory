package com.kyovo.template.infrastructure.api

import com.kyovo.template.domain.model.health.HealthStatus
import com.kyovo.template.domain.port.primary.CheckHealthUseCase
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.server.testing.testApplication
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class ApiStatusRouteTest {
    @Test
    fun `given a healthy service when calling the versioned status then it answers ok with status up`() {
        testApplication {
            // Given
            application { configureApi(ApiDependencies(CheckHealthUseCase { HealthStatus.UP })) }

            // When
            val response = client.get("/api/v1/status")

            // Then
            assertThat(response.status).isEqualTo(HttpStatusCode.OK)
            assertThat(response.bodyAsText()).isEqualTo("""{"status":"UP"}""")
            OpenApiContract().assertResponseConforms(
                "GET",
                "/api/v1/status",
                response.status.value,
                response.contentType().toString(),
                response.bodyAsText(),
            )
        }
    }
}
