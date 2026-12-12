package com.kyovo.template.app.http

import com.kyovo.template.domain.HealthStatus
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity

fun healthResponseOf(status: HealthStatus): ResponseEntity<HealthResponse> {
    val httpStatus = when (status) {
        HealthStatus.UP -> HttpStatus.OK
        HealthStatus.DOWN -> HttpStatus.SERVICE_UNAVAILABLE
    }
    return ResponseEntity.status(httpStatus).body(HealthResponse(status.name))
}
