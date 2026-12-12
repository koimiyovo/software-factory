package com.kyovo.template.app.configuration

import com.kyovo.template.application.CheckHealth
import com.kyovo.template.application.port.HealthProbe
import com.kyovo.template.infrastructure.health.ProcessHealthProbe
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class UseCaseConfiguration {
    @Bean
    fun healthProbe(): HealthProbe {
        return ProcessHealthProbe()
    }

    @Bean
    fun checkHealth(healthProbe: HealthProbe): CheckHealth {
        return CheckHealth(healthProbe)
    }
}
