package com.kyovo.template.app.http

import com.kyovo.template.application.CheckHealth
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping(API_V1)
class ApiStatusController(private val checkHealth: CheckHealth) {
    @GetMapping("/status")
    fun status(): ResponseEntity<HealthResponse> {
        return healthResponseOf(checkHealth.execute())
    }
}
