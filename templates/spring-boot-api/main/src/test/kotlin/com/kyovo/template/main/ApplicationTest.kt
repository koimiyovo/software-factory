package com.kyovo.template.main

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get

@SpringBootTest
@AutoConfigureMockMvc
class ApplicationTest(@Autowired private val mockMvc: MockMvc) {
    @Test
    fun `given the production wiring when calling health then the real adapters answer up`() {
        // When
        val result = mockMvc.get("/health")

        // Then
        result.andExpect {
            status { isOk() }
            jsonPath("$.status") { value("UP") }
        }
    }

    @Test
    fun `given the production wiring when calling an unknown route then it answers a problem details document`() {
        // When
        val result = mockMvc.get("/api/v1/unknown")

        // Then
        result.andExpect {
            status { isNotFound() }
            content { contentTypeCompatibleWith("application/problem+json") }
        }
    }
}
