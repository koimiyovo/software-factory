package com.kyovo.template.app.http

const val API_V1 = "/api/v1"

const val HEALTH_PATH = "/health"

val versionedApiPath: Regex = Regex("^/api/v[1-9][0-9]*/.+")

val technicalPaths: Set<String> = setOf(HEALTH_PATH, "/error")
