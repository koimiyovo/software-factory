package com.kyovo.template.infrastructure.api

import com.kyovo.template.domain.model.health.HealthStatus
import com.kyovo.template.domain.port.primary.CheckHealthUseCase
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class HealthyServiceConfiguration {
    @Bean
    fun checkHealth(): CheckHealthUseCase {
        return CheckHealthUseCase { HealthStatus.UP }
    }
}
