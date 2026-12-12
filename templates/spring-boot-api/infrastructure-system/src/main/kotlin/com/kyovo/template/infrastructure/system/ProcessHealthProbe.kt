package com.kyovo.template.infrastructure.system

import com.kyovo.template.domain.model.health.HealthStatus
import com.kyovo.template.domain.port.secondary.HealthProbe

class ProcessHealthProbe : HealthProbe {
    override fun status(): HealthStatus {
        return HealthStatus.UP
    }
}
