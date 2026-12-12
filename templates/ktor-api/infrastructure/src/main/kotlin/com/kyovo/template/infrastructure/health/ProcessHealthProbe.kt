package com.kyovo.template.infrastructure.health

import com.kyovo.template.application.port.HealthProbe
import com.kyovo.template.domain.HealthStatus

class ProcessHealthProbe : HealthProbe
{
    override fun status(): HealthStatus
    {
        return HealthStatus.UP
    }
}
