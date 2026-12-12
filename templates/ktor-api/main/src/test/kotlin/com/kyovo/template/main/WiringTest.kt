package com.kyovo.template.main

import com.kyovo.template.infrastructure.api.configureApi
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.testApplication
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class WiringTest {
    @Test
    fun `given the production wiring when calling health then the real adapters answer up`() {
        testApplication {
            // Given
            application { configureApi(wiredDependencies()) }

            // When
            val response = client.get("/health")

            // Then
            assertThat(response.status).isEqualTo(HttpStatusCode.OK)
            assertThat(response.bodyAsText()).isEqualTo("""{"status":"UP"}""")
        }
    }
}
