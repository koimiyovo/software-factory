package com.kyovo.template.app

import com.kyovo.template.application.CheckHealth
import com.kyovo.template.infrastructure.health.ProcessHealthProbe
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty

fun main()
{
    val port = System.getenv("PORT")?.toInt() ?: DEFAULT_PORT
    val dependencies = Dependencies(CheckHealth(ProcessHealthProbe()))
    embeddedServer(Netty, port = port, host = "0.0.0.0") {
        configure(dependencies)
    }.start(wait = true)
}

private const val DEFAULT_PORT = 8080
