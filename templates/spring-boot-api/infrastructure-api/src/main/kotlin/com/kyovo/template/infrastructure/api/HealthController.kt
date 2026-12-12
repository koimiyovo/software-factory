package com.kyovo.template.infrastructure.api

import com.kyovo.template.domain.port.primary.CheckHealthUseCase
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class HealthController(private val checkHealth: CheckHealthUseCase) {
    @GetMapping(HEALTH_PATH)
    fun health(): ResponseEntity<HealthResponse> {
        return healthResponseOf(checkHealth.execute())
    }
}
