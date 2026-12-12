package com.kyovo.template.infrastructure.api

import com.kyovo.template.domain.port.primary.CheckHealthUseCase
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping(API_V1)
class ApiStatusController(private val checkHealth: CheckHealthUseCase) {
    @GetMapping("/status")
    fun status(): ResponseEntity<HealthResponse> {
        return healthResponseOf(checkHealth.execute())
    }
}
