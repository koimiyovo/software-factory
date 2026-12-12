package com.kyovo.template.app.http

import com.kyovo.template.application.CheckHealth
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class HealthController(private val checkHealth: CheckHealth) {
    @GetMapping(HEALTH_PATH)
    fun health(): ResponseEntity<HealthResponse> {
        return healthResponseOf(checkHealth.execute())
    }
}
