package com.kyovo.template.infrastructure.api

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get

@SpringBootTest
@AutoConfigureMockMvc
class ApiEndpointsTest(@Autowired private val mockMvc: MockMvc) {
    @Test
    fun `given a healthy service when calling the versioned status then it answers ok with status up`() {
        // When
        val result = mockMvc.get("/api/v1/status")

        // Then
        result.andExpect {
            status { isOk() }
            jsonPath("$.status") { value("UP") }
        }
        val response = result.andReturn().response
        OpenApiContract().assertResponseConforms(
            "GET",
            "/api/v1/status",
            response.status,
            checkNotNull(response.contentType),
            response.contentAsString,
        )
    }

    @Test
    fun `when calling an unknown route then it answers a problem details document`() {
        // When
        val result = mockMvc.get("/api/v1/unknown")

        // Then
        result.andExpect {
            status { isNotFound() }
            content { contentTypeCompatibleWith("application/problem+json") }
        }
    }
}
