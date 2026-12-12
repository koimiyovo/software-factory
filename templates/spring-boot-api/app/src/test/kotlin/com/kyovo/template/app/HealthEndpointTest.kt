package com.kyovo.template.app

import com.kyovo.template.application.port.HealthProbe
import com.kyovo.template.domain.HealthStatus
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
@Import(HealthEndpointTest.UnhealthyProbeConfiguration::class)
class HealthEndpointTest(@Autowired private val mockMvc: MockMvc) {
    @TestConfiguration
    class UnhealthyProbeConfiguration {
        @Bean
        @Primary
        fun unhealthyProbe(): HealthProbe {
            return HealthProbe { HealthStatus.DOWN }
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
    }
}
