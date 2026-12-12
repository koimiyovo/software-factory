package com.kyovo.template.app

import com.kyovo.template.app.http.apiRoutes
import com.kyovo.template.app.http.healthRoutes
import com.kyovo.template.app.http.installProblemDetails
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.routing.routing

fun Application.configure(dependencies: Dependencies) {
    install(ContentNegotiation) {
        json()
    }
    installProblemDetails()
    routing {
        healthRoutes(dependencies.checkHealth, "/health")
        apiRoutes(dependencies)
    }
}
