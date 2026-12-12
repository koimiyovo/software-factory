package com.kyovo.template.main

import com.kyovo.template.application.health.CheckHealthService
import com.kyovo.template.infrastructure.api.ApiDependencies
import com.kyovo.template.infrastructure.system.ProcessHealthProbe

fun wiredDependencies(): ApiDependencies {
    val healthProbe = ProcessHealthProbe()
    return ApiDependencies(CheckHealthService(healthProbe))
}
