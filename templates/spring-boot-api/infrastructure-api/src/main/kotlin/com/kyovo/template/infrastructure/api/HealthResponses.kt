package com.kyovo.template.infrastructure.api

import com.kyovo.template.domain.model.health.HealthStatus
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity

fun healthResponseOf(status: HealthStatus): ResponseEntity<HealthResponse> {
    val httpStatus = when (status) {
        HealthStatus.UP -> HttpStatus.OK
        HealthStatus.DOWN -> HttpStatus.SERVICE_UNAVAILABLE
    }
    return ResponseEntity.status(httpStatus).body(HealthResponse(status.name))
}
