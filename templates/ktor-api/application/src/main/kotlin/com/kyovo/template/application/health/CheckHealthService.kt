package com.kyovo.template.application.health

import com.kyovo.template.domain.model.health.HealthStatus
import com.kyovo.template.domain.port.primary.CheckHealthUseCase
import com.kyovo.template.domain.port.secondary.HealthProbe

class CheckHealthService(private val probe: HealthProbe) : CheckHealthUseCase {
    override fun execute(): HealthStatus {
        return probe.status()
    }
}
