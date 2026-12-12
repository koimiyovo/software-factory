package com.kyovo.template.app.http

import com.kyovo.template.app.Dependencies
import io.ktor.server.routing.Route
import io.ktor.server.routing.route

val versionedApiPath: Regex = Regex("^/api/v[1-9][0-9]*/.+")

val technicalPaths: Set<String> = setOf("/health")

fun apiVersion(version: Int): String {
    return "/api/v$version"
}

fun Route.apiRoutes(dependencies: Dependencies) {
    route(apiVersion(1)) {
        healthRoutes(dependencies.checkHealth, "/status")
    }
}
