package com.kyovo.template.infrastructure.api

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping(API_V1)
class ThingController {
    @GetMapping("/things/{failure}")
    fun thing(@PathVariable failure: String): String {
        throw when (failure) {
            "invalid" -> InvalidThingNameException()
            "conflict" -> ThingAlreadyExistsException()
            else -> UnknownThingException()
        }
    }
}
