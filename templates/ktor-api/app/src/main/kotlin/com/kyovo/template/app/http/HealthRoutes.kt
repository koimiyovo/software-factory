package com.kyovo.template.app.http

import com.kyovo.template.application.CheckHealth
import com.kyovo.template.domain.HealthStatus
import io.ktor.http.HttpStatusCode
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get

fun Route.healthRoutes(checkHealth: CheckHealth, path: String) {
    get(path) {
        val status = checkHealth.execute()
        call.respond(httpStatusOf(status), HealthResponse(status.name))
    }
}

private fun httpStatusOf(status: HealthStatus): HttpStatusCode {
    return when (status)
    {
        HealthStatus.UP -> HttpStatusCode.OK
        HealthStatus.DOWN -> HttpStatusCode.ServiceUnavailable
    }
}
