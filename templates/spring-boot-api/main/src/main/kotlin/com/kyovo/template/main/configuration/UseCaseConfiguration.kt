package com.kyovo.template.main.configuration

import com.kyovo.template.application.health.CheckHealthService
import com.kyovo.template.domain.port.primary.CheckHealthUseCase
import com.kyovo.template.domain.port.secondary.HealthProbe
import com.kyovo.template.infrastructure.system.ProcessHealthProbe
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class UseCaseConfiguration {
    @Bean
    fun healthProbe(): HealthProbe {
        return ProcessHealthProbe()
    }

    @Bean
    fun checkHealth(healthProbe: HealthProbe): CheckHealthUseCase {
        return CheckHealthService(healthProbe)
    }
}
