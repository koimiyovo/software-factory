package com.kyovo.template.domain.port.primary

import com.kyovo.template.domain.model.health.HealthStatus

fun interface CheckHealthUseCase {
    fun execute(): HealthStatus
}
