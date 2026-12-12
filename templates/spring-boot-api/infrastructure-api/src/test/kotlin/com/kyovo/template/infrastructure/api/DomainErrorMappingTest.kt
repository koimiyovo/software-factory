package com.kyovo.template.infrastructure.api

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get

@SpringBootTest
@AutoConfigureMockMvc
class DomainErrorMappingTest(@Autowired private val mockMvc: MockMvc) {
    @Test
    fun `given a use case rejecting an invalid value when calling the route then it answers bad request`() {
        // When
        val result = mockMvc.get("/api/v1/things/invalid")

        // Then
        result.andExpect { status { isBadRequest() } }
    }

    @Test
    fun `given a use case not finding a resource when calling the route then it answers a not found problem with the domain message`() {
        // When
        val result = mockMvc.get("/api/v1/things/missing")

        // Then
        result.andExpect {
            status { isNotFound() }
            content { contentTypeCompatibleWith("application/problem+json") }
            jsonPath("$.detail") { value("Thing 42 does not exist.") }
        }
    }

    @Test
    fun `given a use case detecting a conflict when calling the route then it answers conflict`() {
        // When
        val result = mockMvc.get("/api/v1/things/conflict")

        // Then
        result.andExpect { status { isConflict() } }
    }
}
