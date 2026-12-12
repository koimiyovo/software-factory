package com.kyovo.template.app

import com.kyovo.template.app.http.technicalPaths
import com.kyovo.template.app.http.versionedApiPath
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping

@SpringBootTest
class RoutesVersioningTest(
    @Autowired @Qualifier("requestMappingHandlerMapping") private val handlerMapping: RequestMappingHandlerMapping,
) {
    @Test
    fun `when listing the application routes then every business route is under a versioned api path`() {
        // When
        val businessPaths = handlerMapping.handlerMethods.keys
            .flatMap { it.patternValues }
            .filterNot { it in technicalPaths }

        // Then
        assertThat(businessPaths).isNotEmpty.allMatch { versionedApiPath.matches(it) }
    }
}
