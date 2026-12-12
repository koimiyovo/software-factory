package com.kyovo.template.infrastructure.api

import com.atlassian.oai.validator.OpenApiInteractionValidator
import com.atlassian.oai.validator.model.Request
import com.atlassian.oai.validator.model.SimpleResponse
import io.swagger.v3.parser.OpenAPIV3Parser
import org.assertj.core.api.Assertions.assertThat

class OpenApiContract {
    private val specification = checkNotNull(javaClass.getResource(SPECIFICATION)) { "$SPECIFICATION is missing" }.readText()
    private val validator = OpenApiInteractionValidator.createForInlineApiSpecification(specification).build()

    fun assertResponseConforms(method: String, path: String, status: Int, contentType: String, body: String) {
        val response = SimpleResponse.Builder.status(status).withContentType(contentType).withBody(body).build()
        val report = validator.validateResponse(path, Request.Method.valueOf(method), response)
        assertThat(report.messages)
            .withFailMessage { "Skill rest-api-design: $method $path breaks openapi.yaml: ${report.messages.joinToString { it.message }}" }
            .isEmpty()
    }

    fun documentedOperations(): Set<String> {
        val paths = OpenAPIV3Parser().readContents(specification).openAPI.paths
        return paths.flatMap { (path, item) -> item.readOperationsMap().keys.map { method -> "$method $path" } }.toSet()
    }

    private companion object {
        const val SPECIFICATION = "/openapi.yaml"
    }
}
