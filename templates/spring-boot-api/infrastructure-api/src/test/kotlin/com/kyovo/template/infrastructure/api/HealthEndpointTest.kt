package com.kyovo.template.infrastructure.api

import com.kyovo.template.domain.model.health.HealthStatus
import com.kyovo.template.domain.port.primary.CheckHealthUseCase
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.context.annotation.Primary
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get

@SpringBootTest
@AutoConfigureMockMvc
@Import(HealthEndpointTest.UnhealthyServiceConfiguration::class)
class HealthEndpointTest(@Autowired private val mockMvc: MockMvc) {
    @TestConfiguration
    class UnhealthyServiceConfiguration {
        @Bean
        @Primary
        fun unhealthyCheckHealth(): CheckHealthUseCase {
            return CheckHealthUseCase { HealthStatus.DOWN }
        }
    }

    @Test
    fun `given an unhealthy service when calling health then it answers service unavailable`() {
        // When
        val result = mockMvc.get("/health")

        // Then
        result.andExpect {
            status { isServiceUnavailable() }
            jsonPath("$.status") { value("DOWN") }
        }
        val response = result.andReturn().response
        OpenApiContract().assertResponseConforms(
            "GET",
            "/health",
            response.status,
            checkNotNull(response.contentType),
            response.contentAsString,
        )
    }
}
