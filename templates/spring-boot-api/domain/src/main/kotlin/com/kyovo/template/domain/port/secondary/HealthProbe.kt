package com.kyovo.template.domain.port.secondary

import com.kyovo.template.domain.model.health.HealthStatus

fun interface HealthProbe {
    fun status(): HealthStatus
}
