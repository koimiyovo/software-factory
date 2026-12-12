package com.kyovo.template.infrastructure.api

import com.kyovo.template.domain.port.primary.CheckHealthUseCase

data class ApiDependencies(val checkHealth: CheckHealthUseCase)
