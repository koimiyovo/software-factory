package com.kyovo.template.main

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication(scanBasePackages = ["com.kyovo.template.infrastructure", "com.kyovo.template.main"])
class Application

fun main(args: Array<String>) {
    runApplication<Application>(*args)
}
