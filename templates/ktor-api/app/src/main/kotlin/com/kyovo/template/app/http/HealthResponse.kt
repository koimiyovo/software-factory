package com.kyovo.template.app.http

import kotlinx.serialization.Serializable

@Serializable
data class HealthResponse(val status: String)
