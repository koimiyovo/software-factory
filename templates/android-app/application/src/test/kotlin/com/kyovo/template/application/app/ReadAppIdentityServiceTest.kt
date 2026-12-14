package com.kyovo.template.application.app

import com.kyovo.template.domain.model.app.AppIdentity
import com.kyovo.template.domain.model.app.AppName
import com.kyovo.template.domain.model.app.AppVersion
import com.kyovo.template.domain.port.secondary.AppIdentitySource
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class ReadAppIdentityServiceTest {
    @Test
    fun `given a source knowing the app when reading the identity then the source identity is returned`() {
        // Given
        val pantry = AppIdentity(AppName("Pantry"), AppVersion("1.2.0"))
        val readAppIdentity = ReadAppIdentityService(AppIdentitySource { pantry })

        // When
        val identity = readAppIdentity.execute()

        // Then
        assertThat(identity).isEqualTo(pantry)
    }
}
