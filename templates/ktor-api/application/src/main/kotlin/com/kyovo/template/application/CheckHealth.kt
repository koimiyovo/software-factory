package com.kyovo.template.application

import com.kyovo.template.application.port.HealthProbe
import com.kyovo.template.domain.HealthStatus

class CheckHealth(private val probe: HealthProbe)
{
    fun execute(): HealthStatus
    {
        return probe.status()
    }
}
