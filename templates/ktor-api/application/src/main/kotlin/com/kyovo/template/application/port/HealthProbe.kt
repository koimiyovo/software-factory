package com.kyovo.template.application.port

import com.kyovo.template.domain.HealthStatus

fun interface HealthProbe {
    fun status(): HealthStatus
}
