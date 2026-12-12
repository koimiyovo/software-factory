package com.kyovo.template.infrastructure.api

import kotlinx.serialization.Serializable

@Serializable
data class HealthResponse(val status: String)
